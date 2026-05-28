package saloon;

public class Master extends Barber {
    public Master(String nameMaster, int n ){
        super(nameMaster,3, n);
    }
    @Override
    public boolean canService(int category, String serviceName) {
        if (category==1){
            return true;
        }
        if (category==2){
            return true;
        }
        if (category ==3){
            return services.contains(serviceName);
        }
        if (category==4){
            return services.contains(serviceName);
        }
        return false;
    }
}
