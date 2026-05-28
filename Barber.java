package saloon;
import java.util.ArrayList;

public class Barber {
    protected String nameMaster;
    protected int lvl;
    protected int income;
    protected int busyUntil;
    protected int num;
    protected boolean isWorkingToday;
    public ArrayList<String> services;

    public Barber(String nameMaster, int lvl, int n) {
        this.nameMaster = nameMaster;
        this.lvl = lvl;
        this.income = 0;
        this.services = new ArrayList<>();
        this.num = n;
        this.isWorkingToday = true;
        this.busyUntil = 0;
    }

    public boolean canService(int category, String serviceName) {
        if (category == 1) return true;
        if (category == 4) return services.contains(serviceName);
        return false;
    }

    public String getNameMaster() {
        return nameMaster;
    }

    public int getIncome() {
        return income;
    }

    public boolean isWorkingToday(int numDay) {
        return (numDay + num) % 4 != 0;
    }

    public void addNameService(String serviceName) {
        services.add(serviceName);
    }

    public int getLvl() {
        return lvl;
    }
}