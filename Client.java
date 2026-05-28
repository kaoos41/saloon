package saloon;

public class Client {
    private String nameHaircut;
    private int arriveTime;
    private int startService;

    public Client(String nameHaircut) {
        this.nameHaircut = nameHaircut;
    }

    public String getNameHaircut() {
        return nameHaircut;
    }

    public int getWaitTime() {
        return startService - arriveTime;
    }

    public void setArriveTime(int time) {
        this.arriveTime = time;
    }

    public void setStartService(int time) {
        this.startService = time;
    }

    public int getArriveTime() {
        return arriveTime;
    }
}