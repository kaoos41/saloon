package saloon;

public class Service{
    private String nameHaircut;
    private String category;
    private int costService;
    private int timeService;
    public Service(String nameHaircut, String category, int costService, int timeService){
        this.nameHaircut = nameHaircut;
        this.category = category;
        this.costService = costService;
        this.timeService = timeService;
    }
    public String getNameHaircut() {
        return nameHaircut;
    }
    public String getCategory() {
        return category;
    }
    public int getCostService() {
        return costService;
    }
    public int getTimeService() {
        return timeService;
    }
    public int getCutNum() {
        if (category.equals("базовая")) return 1;
        if (category.equals("обычная")) return 2;
        if (category.equals("сложная")) return 3;
        return 4;
    }
}
