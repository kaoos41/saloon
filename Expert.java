package saloon;

public class Expert extends Barber{
    public Expert(String nameMaster,int n){
        super(nameMaster,2,n);
    }
    @Override
    public boolean canService(int category, String serviceName) {
        if (category==1){
            return true;
        }
        if (category==2){
            return services.contains(serviceName);
        }
        return false;
    }
}

