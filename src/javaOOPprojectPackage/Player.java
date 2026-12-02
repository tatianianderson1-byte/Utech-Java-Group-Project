package javaOOPprojectPackage;

public class Player extends Person {
	
	//Final minimum age made static so that it is shared across objects. 
	public static final int minimum_age = 17;
	
	private String position;
	private int jerseynumber;
	private int goals;
	private String playingStatus;
	
	//primary constructor
	public Player(String idNumber, String name, int age, String gender,String position, int jerseynumber, int goals, String playingStatus)throws TeamException
	{
		super(idNumber,name,age,gender);
		
		if(age<0)
		{
			throw new TeamException("Age cannot be negative.");
		}
		if (position == null || position.trim().isEmpty()) throw new IllegalArgumentException("Position cannot be empty.");
		if (jerseynumber <= 0) throw new IllegalArgumentException("Jersey number must be positive.");
		if (goals < 0) throw new TeamException("Goals cannot be negative.");
		if (playingStatus == null || playingStatus.trim().isEmpty()) throw new IllegalArgumentException("Playing status cannot be empty.");
		this.position = position.trim();
		this.jerseynumber=jerseynumber;
		this.goals=goals;
		this.playingStatus=playingStatus;
		validatePlayer();
		
	}
	
	public void validatePlayer()throws TeamException
	{
		if(getAge() < minimum_age)
		{
			throw new TeamException("Player must be at least " + minimum_age + " years old");
		}
	}
	
	//Goals being validated.
	public void updateGoals(int goalsScored)throws TeamException
	{
		if(goalsScored < 0 )
		{
			throw new TeamException("Goals scored cannot be negative.");
		}
		this.goals+=goalsScored;
	}
	
	//abstract method being implemented.
	@Override
	public String roles()
	{
		return "Player #" + jerseynumber + "("+ position +"):" + getName() + "|Goals: " + goals + "| Status: " + playingStatus;
	}

	//getters and setters
	public String getPosition() {
		return position;
	}

	public void setPosition(String position) {
		if (position == null || position.trim().isEmpty()) throw new IllegalArgumentException("Position cannot be empty.");
		this.position = position.trim();
	}

	public int getJerseynumber() {
		return jerseynumber;
	}

	public void setJerseynumber(int jerseynumber) {
		if (jerseynumber <= 0 ) throw new IllegalArgumentException("jersey cannot be empty.");
		this.jerseynumber = jerseynumber;
	}

	public int getGoals() {
		return goals;
	}

	public void setGoals(int goals)throws TeamException{
		if(goals < 0)
		{
			throw new TeamException("Goals cannot be negative");
		}
		this.goals = goals;
	}

	public String getPlayingStatus() {
		return playingStatus;
	}

	public void setPlayingStatus(String playingStatus) {
		if(playingStatus == null || playingStatus.trim().isEmpty())throw new   IllegalArgumentException("playing status cannot be empty.");
		this.playingStatus = playingStatus.trim();
	}

	@Override
	public String toString() {
		return "Player [" + super.toString() + ",position" + position + ", jerseynumber=" + jerseynumber + ", goals=" + goals
				+ ", playingStatus=" + playingStatus + "]";
	}
	
	
	
	
	

}
