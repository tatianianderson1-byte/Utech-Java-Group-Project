package javaOOPprojectPackage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.List;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;

public class Main {
	
	    private static List<FootballTeam> teams = new ArrayList<>();
	    private static List<Spectator> spectators = new ArrayList<>();
	    private static StadiumFixtureManagement fixtureManager = new StadiumFixtureManagement();
	    private static StadiumShop shop = new StadiumShop();
	    private static LeagueCommissioner commissioner = new LeagueCommissioner("C001", "Devon Clarke", 45, "Male");
	
	    //One save file stores the program data so it can be restored next time.
	private static final String SAVE_FILE = "kpfl-system.dat";

	public static void main(String[] args) {
		Scanner input = new Scanner(System.in);
		
		// on the very first run when no save file exists.
		boolean loaded = loadSystemData();
		if (!loaded) {
			try {
				seedSampleData(teams, spectators, fixtureManager, commissioner);
			} catch (TeamException | FixtureException e) {
				System.out.println("Initial setup error: " + e.getMessage());
			}
		}
		MatchOperationsMenu matchMenu = new MatchOperationsMenu(fixtureManager,teams);
		
		while(true)
		{
			
			// team, personnel, stadium, fixture, match, sales, reports, and save options.
			System.out.println("\n=== JAMAICAN FOOTBALL LEAGUE & MATCH-DAY MANAGEMENT SYSTEM ===");
			System.out.println("1. Team Management");
			System.out.println("2. Player and Coach Management");
			System.out.println("3. Stadium Management");
			System.out.println("4. Fixture Management");
			System.out.println("5. Match Official Management");
			System.out.println("6. Record Match Results");
			System.out.println("7. View League Standings");
			System.out.println("8. Ticket Sales");
			System.out.println("9. Stadium Shop");
			System.out.println("10. Management Reports");
			System.out.println("11. Save System Data");
			System.out.println("12. Exit");
			System.out.print("Choose an option: ");
			
			String raw = input.nextLine().trim();
			int choice;
			try { choice = Integer.parseInt(raw); }
			catch (NumberFormatException ex) { System.out.println("Please enter a number from 1 to 12."); continue; }
			try {
				switch(choice) {
				case 1: teamMagementMenu(input); break;
				case 2: addPersonnelFlow(input); break;
				case 3: registerStadiumFlow(input); break;
				case 4: scheduleFixtureFlow(input); break;
				case 5: matchMenu.run(input); break; // officials submenu is inside Match Operations
				case 6: matchMenu.run(input); break; // includes record-result operation
				case 7: printStandings(); break;
				case 8: processTicketSaleFlow(input); break;
				case 9: shopMenu(input); break;
				case 10: printReports(); break;
				case 11: saveSystemData(); break; // Save all core data to the save file.
				case 12: saveSystemData(); System.out.println("Closing KPFL Management System."); input.close(); return; //Save automatically before exiting
				default: System.out.println("Choose a valid option from 1 to 12.");
			}
			} catch(TeamException | FixtureException | IllegalArgumentException | IllegalStateException e) {
				System.out.println("Error: " + e.getMessage());
			}
		}

	}
	
	private static void saveSystemData() {
		try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
			
            out.writeObject(new Object[] { teams, spectators, fixtureManager, commissioner });
			System.out.println("System data saved to " + new File(SAVE_FILE).getAbsolutePath());
		} catch (IOException e) {
			System.out.println("Could not save system data: " + e.getMessage());
		}
	}

	
	private static boolean loadSystemData() {
		File file = new File(SAVE_FILE);
		if (!file.exists()) {
			System.out.println("No saved data found. Starting with sample data.");
			return false;
		}
		try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
			
            Object[] saved = (Object[]) in.readObject();
            teams = (List<FootballTeam>) saved[0];
            spectators = (List<Spectator>) saved[1];
            fixtureManager = (StadiumFixtureManagement) saved[2];
            commissioner = (LeagueCommissioner) saved[3];
			System.out.println("Saved system data loaded successfully.");
			return true;
		} catch (IOException | ClassNotFoundException | ClassCastException e) {
			System.out.println("Could not load saved data: " + e.getMessage());
			System.out.println("Starting with sample data instead.");
			return false;
		}
	}

	
	private static void teamMagementMenu(Scanner input )throws TeamException{
		while(true)
		{
			System.out.println("\n---Team Mangemennt---");
			System.out.println("1.Register Team");
			System.out.println("2.Search Team");
			System.out.println("3.Display team ");
			System.out.println("4.Approve Team");
			System.out.println("5.Suspend Team");
			System.out.println("6.Reinstate Team");
			System.out.println("0.Back");
			System.out.println("Select:");
			
			String option = input.nextLine().trim();
			if(option.equals("0"))return;
			
			switch(option) {
			case "1":registerTeamFlow(input); break;
			case "2":System.out.println("Team name or registration number");
			FootballTeam found=findItem(input.nextLine().trim()); 
			if(found==null) System.out.println("Team not found."); else found.display(); break;
			
			case "3": if(teams.isEmpty())System.out.println("No teams registered.");
			
			case "4": changeTeamStatus(input, "Registered"); break;
			case "5": changeTeamStatus(input, "Suspended"); break;
			case "6": changeTeamStatus(input, "Registered"); break;
			default: System.out.println("Invalid option.");
			
			
	
			
			}
		}
	}
	
	private static void changeTeamStatus(Scanner input, String status) throws TeamException {
		System.out.print("Team name or registration number: "); FootballTeam team=findItem(input.nextLine().trim());
		if(team==null) { System.out.println("Team not found."); return; }
		if(status.equals("Registered")) commissioner.approveRegistration(team); else commissioner.suspendTeam(team);
		System.out.println("Team status updated to " + status + ".");
	}
	private static void registerStadiumFlow(Scanner input) throws FixtureException {
		System.out.print("Stadium ID: "); String id=input.nextLine().trim();
		System.out.print("Stadium name: "); String name=input.nextLine().trim();
		System.out.print("Location: "); String location=input.nextLine().trim();
		System.out.print("Seating capacity: "); int capacity=Integer.parseInt(input.nextLine().trim());
		System.out.print("Field condition: "); String condition=input.nextLine().trim();
		fixtureManager.registerStadium(new Stadium(id,name,location,capacity,condition));
		System.out.println("Stadium registered.");
}
	
	
	// before asking the fixture manager to schedule the fixture.
		private static void scheduleFixtureFlow(Scanner input) throws FixtureException {
			System.out.print("Fixture ID: "); String id=input.nextLine().trim();
			System.out.print("Home team registration number/name: "); FootballTeam home=findItem(input.nextLine().trim());
			System.out.print("Away team registration number/name: "); FootballTeam away=findItem(input.nextLine().trim());
			System.out.print("Stadium ID: "); String stadiumId=input.nextLine().trim();
			if(home==null || away==null) throw new FixtureException("Could not find one or both teams.");
			System.out.print("Kickoff date/time (yyyy-MM-dd HH:mm): "); String dateTime=input.nextLine().trim();
			LocalDateTime kickoff; try { kickoff=LocalDateTime.parse(dateTime, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")); } catch(Exception ex) { throw new FixtureException("Date/time format must be yyyy-MM-dd HH:mm."); }
			fixtureManager.scheduleFixture(id,home,away,stadiumId,kickoff); System.out.println("Fixture scheduled.");
		}
		private static void printStandings() throws TeamException {
			List<FootballTeam> standings=LeagueStandings.calculate(teams,fixtureManager.getFixtures());
			System.out.println("\n--- League Standings ---"); if(standings.isEmpty()) { System.out.println("No teams registered."); return; }
			for(int i=0;i<standings.size();i++) System.out.println((i+1)+". "+standings.get(i).getTeamName()+" | "+standings.get(i).getPoints()+" points");
		}
		private static void shopMenu(Scanner input) {
			System.out.println("\n--- Stadium Shop ---"); shop.retrieveFoodItemInventory(); shop.retrieveMerchandiseInventory();
			System.out.println("Current shop transaction flow is available through the ticket/shop sale option in this prototype; inventory can be reviewed here.");
	}
	
	
	
	
	
	
	private static void seedSampleData(List<FootballTeam> teams,List<Spectator> spectators,StadiumFixtureManagement fixtureManager,LeagueCommissioner commissioner)throws TeamException, FixtureException{
		
		Stadium stadium = new Stadium ("S1", "National Stadium", "Kingston", 35000, "Good");
		fixtureManager.registerStadium(stadium);
		
		FootballTeam teamA = new FootballTeam("Cavalier FC", "Kingston", "T001", 25,"Pending");
		teamA.addPlayer(new Player("P001", "Shaniel Thomas", 22, "Male", "Forward", 9, 0, "Available"));
        teamA.addCoach(new Coach("CH01", "Rudolph Speid", 50, "Male", "UEFA A", "Head Coach", "T001"));
        commissioner.approveRegistration(teamA);

        FootballTeam teamB = new FootballTeam("Arnett Gardens FC", "Kingston", "T002", 25, "Pending");
        teamB.addPlayer(new Player("P002", "Warner Brown", 23, "Male", "Striker", 11, 0, "Available"));
        teamB.addCoach(new Coach("CH02", "Xavier Gilbert", 46, "Male", "CONCACAF A", "Head Coach", "T002"));
        commissioner.approveRegistration(teamB);
        
        teams.add(teamA);
        teams.add(teamB);
        
        fixtureManager.scheduleFixture("F001", teamA, teamB, "S1", LocalDateTime.of(2026, 12,6,17,0));
		spectators.add(new Spectator("SP001", "Tanya Campbell", 26,"Female"));
		
		
	}
	
	
	private static void registerTeamFlow(Scanner input)throws TeamException{
		System.out.println("Team name: ");
		String name = input.nextLine().trim();
		System.out.println("Parish: ");
		String parish = input.nextLine().trim();
		System.out.println("Registration Number: ");
		String regNo = input.nextLine().trim();
		System.out.println("Squad size: ");
		int squadSize;
		
		try{
			squadSize = Integer.parseInt(input.nextLine().trim());
		}catch (NumberFormatException e)
		{
			System.out.println("Invalid squad size.Enter a whole number. ");
			return;
		}
		
		FootballTeam team = new FootballTeam(name,parish,regNo,squadSize,"Pending");
		teams.add(team);
		System.out.println("Team registered with status Pending.");
		
		
		System.out.println("Approve registeration now? (yes/no");
		String approve = input.nextLine().trim();
		if(approve.equalsIgnoreCase("Yes")) {
			commissioner.approveRegistration(team);
			System.out.println("Team approved and set to Registered.");
		}
		
		
	}
	
	private static void addPersonnelFlow(Scanner input)throws TeamException{
		System.out.print("Enter team registration number or name: ");
		String teamQuery = input.nextLine().trim();
		
		FootballTeam team = findItem(teamQuery);
		
		if(team == null) {
			throw new TeamException("Team not found: " + teamQuery);
		}
		
		System.out.println("1. Add player");
		System.out.println("2. Add Coach");
		System.out.print("Choose");
		int type = Integer.parseInt(input.nextLine().trim());
		
		System.out.println("ID number: ");
		String id = input.nextLine().trim();
		System.out.println("name: ");
		String name = input.nextLine().trim();
		System.out.println("ID numner: ");
		int age;
		
		try{
			age = Integer.parseInt(input.nextLine().trim());
		
		}catch(NumberFormatException e) {
			System.out.println("Age must be a whole number.");
			return;
		}
		System.out.println("Gender: ");
		String gender = input.nextLine().trim();
		
		if(type == 1)
		{
			System.out.print("Position: ");
			String position = input.nextLine().trim();
			System.out.print("Jersey number: ");
			
			int jersey = 0;
			
			try{
				jersey = Integer.parseInt(input.nextLine().trim());
			}catch(NumberFormatException e) {
				System.out.println("Jersey number must be a whole number.");
			}
			System.out.print("Playing status: ");
			String status = input.nextLine().trim();
			
			
			Player player = new Player(id, name, age, gender, position, jersey, 0, status);
			team.addPlayer(player);
			
			System.out.print("Player added to  " + team.getTeamName() + ".");
			
		}else if(type == 2) {
			System.out.print("Qualification: ");
			String qualification = input.nextLine().trim();
			System.out.print("Coaching role: ");
			String role  = input.nextLine().trim();
			
			Coach coach = new Coach(id, name, age, gender, qualification,role,team.getRegistrationNumber());
			team.addCoach(coach);
			System.out.println("Coach added to " + team.getTeamName()+ ".");
			
		}else {
			System.out.println("Ivalid choice.");
		}
		
	}
	
	
	
	private static void registerStadiumAndFixtureFlow(Scanner input)throws FixtureException{
		System.out.println("1.Register a new stadium ");
		System.out.println("2.Schedule a fixture");
		System.out.println("Choose: ");
		int action = Integer.parseInt(input.nextLine().trim());
		
		if(action == 1)
		{
			System.out.println("Stadium ID: ");
			String id = input.nextLine().trim();
			System.out.println("Stadium name: ");
			String name = input.nextLine().trim();
			System.out.println("Location: ");
			String location = input.nextLine().trim();
			System.out.println("Seating capacity: ");
			int capacity = 0;
			
			try{
				capacity= Integer.parseInt(input.nextLine().trim());
			}catch(NumberFormatException e )
			{
				System.out.println("Capacity must be a whole number.");
			}
			System.out.println("Field condition: ");
			String condition = input.nextLine().trim();
			
			Stadium stadium = new Stadium(id, name, location, capacity, condition);
			fixtureManager.registerStadium(stadium);
			System.out.println ("Stadium registered.");
		}else if(action == 2)
		{
			System.out.println("Fixture ID: ");
			String fixtureId = input.nextLine().trim();
			System.out.println("Home team registration # or name: ");
			String homeReg = input.nextLine().trim();
			System.out.println("Away team registration #: ");
			String awayReg = input.nextLine().trim();
			System.out.println("Stadium ID: ");
			String stadiumId = input.nextLine().trim();
			
			FootballTeam home = findItem(homeReg);
			FootballTeam away = findItem(awayReg);
			
			if(home == null || away == null) {
				throw new FixtureException("Home or away team was not found.");
			}
			
			if(home == away)
			{
				throw new FixtureException("A team cannot play against itself.");
			}
			
			LocalDateTime kickoff = LocalDateTime.now().plusDays(1).withHour(16).withMinute(0).withNano(0);
			fixtureManager.scheduleFixture(fixtureId, home, away, stadiumId, kickoff);
			System.out.println("Fixture scheduled for  " + kickoff + ".");
		
			
		}else {
			System.out.println("Invalid chocie.");
		}
		
		
		
	}
	
	private static void searchMenuFlow(Scanner input) throws FixtureException{
		
		System.out.println("1.Search team");
		System.out.println("2.Search player");
		System.out.println("3. Search Fixture ");
		System.out.println("Choose: ");
		int option = Integer.parseInt(input.nextLine().trim());
		
		if(option == 1)
		{
			System.out.println("1.Enter team registration number or name: ");
			String query = input.nextLine().trim();
			
			FootballTeam found = findItem(query);
			if(found == null)
			{
				System.out.println("No team found matching " + query + ".");
			}else {
				found.display();
			}
			
		}else if (option == 2)
		{
			System.out.println("Enter player ID or name ");
			String query = input.nextLine().trim();
			boolean foundPlayer = false;
			
			for(FootballTeam team : teams ) {
				Player byId = team.findById(query);
				if(byId != null) {
					System.out.println("Team: " + team.getTeamName() + "|" + byId.roles());
					foundPlayer = true;
					break;
				}
				for(Player p : team.getPlayers()) {
					if(p.getName().equalsIgnoreCase(query)) {
						System.out.println("Team: " + team.getTeamName() + "|" + p.roles());
						foundPlayer = true;
						break;
					}
				}
				if(foundPlayer) {
					break;
				}
			}
			if(!foundPlayer) {
			System.out.println("No players found matching " + query + ".");}
				
		}else if(option == 3)
		{
			System.out.println("Enter fixture ID: "  );
			String fixtureId = input.nextLine().trim();
			
			Fixture fixture = fixtureManager.findFixture(fixtureId);
			
			if(fixture == null) {
			System.out.println("Fixture not found:");
			}else{
				
			}
				System.out.println("Fixture found");
				System.out.println(fixture);
			}else{
				System.out.println("Invalid choice. ");
			}
		
	}
	
	private static FootballTeam findItem(String item) {
		if(item == null || item.trim().isEmpty()) {
		return null;
		}
		
	String query = item.trim();
	for(FootballTeam team : teams ) {
		
		boolean regMatch = team.getRegistrationNumber()!=null && team.getRegistrationNumber().equalsIgnoreCase(query);
		boolean nameMatch = team.getTeamName()!=null && team.getTeamName().equalsIgnoreCase(query);
		if(regMatch || nameMatch)
		{
			return team;
		}
	}
	return null;
	
}
	private static void processTicketSaleFlow(Scanner input) {
		if(spectators.isEmpty() || fixtureManager.getFixtures().isEmpty()) {
			System.out.println("Need at least one spectator and one fixture. " );
			return;
		}
		
		System.out.println("sale ID: ");
		int saleId;
		
		try{
			saleId = Integer.parseInt(input.nextLine().trim());
		}catch(NumberFormatException e) {
			System.out.println("Sale ID must be whole number");
			return;
		}
		System.out.println("Ticket ID ");
		int ticketId = Integer.parseInt(input.nextLine().trim());
		

		int qty = 1;
		
		
		System.out.println("Payment received($): ");
		
		double paid;
		
		try{
			paid = Double.parseDouble(input.nextLine().trim());
			
		}catch (NumberFormatException e) {
            System.out.println("Payment must be a valid amount.");
            return;
        }
		
		Ticket ticket = new Ticket(ticketId, fixtureManager.getFixtures().get(0), 1200.00, "Bleachers", "General");
		Transaction tx = new Transaction(saleId, LocalDate.now());
		
		tx.addItem(new TransactionItem(ticket));
		
		tx.setPaymentReceived(paid);
		
		try {
			shop.processTransaction(spectators.get(0), tx);
		}catch(Exception e) {
			System.out.println("Transaction failed: " + e.getMessage());
		}
		
		
		tx.displayTransactionDetails();
	}
	
	
	private static void printReports()throws TeamException{
		System.out.println("\n---Report 1: League Standings---");
		List<FootballTeam> standings = LeagueStandings.calculate(teams,  fixtureManager.getFixtures());
		for (int i=0;i<standings.size(); i++)
		{
			FootballTeam t = standings.get(i);
			System.out.println((i+1) + "." + t.getTeamName() + "(" + t.getParish() + ") - " + t.getPoints() + "pts");
			
		}
		
		System.out.println("\n---Report 2: Fixture & Stadiums---");
		for (Fixture f : fixtureManager.getFixtures()){
			System.out.println(f);
		}
		
		System.out.println("\n---Report 3. Stadium Shop GCT & Inventory---");
		System.out.println("GCT Rate: " + shop.gettaxRate()* 100 + "%");
		
		
		System.out.println("\n--- Food Inventory ---");
        shop.retrieveFoodItemInventory();

        System.out.println("\n--- Merchandise Inventory ---");
        shop.retrieveMerchandiseInventory();

        System.out.println("\n--- Ticket Inventory ---");
        shop.retrieveTicketInventory(fixtureManager);
    }
		
		
	
	private static void showPolymorphismDemo() throws TeamException,FixtureException
	{
		Person coachPerson = new Coach("CH03", "Andrew Edwards", 44, "Male", "UEFA B", "Assistant Coach", "T001");
		Person playerPerson = new Player("P003", "Kaheim Dixon", 23, "Male", "Winger", 7,0,"Available");
		Person officialPerson = new MatchOfficial("M001", "Denae Francis", 34, "Female", "Referee","FIFA");
	
		List<Person>people = new ArrayList<>();
		people.add(commissioner);
		people.add(coachPerson);
		people.add(playerPerson);
		people.add(officialPerson);
		if(!spectators.isEmpty())
		{
			people.add(spectators.get(0));
		}
		
		System.out.println("\n---Polymorphism Demo (Person.roles())---");
		for(Person person:people)
		{
			System.out.println(person.roles());
		}
	}
	
	
	
	
}
	

