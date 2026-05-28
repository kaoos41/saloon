package saloon;

public class Beginner extends Barber{
    public Beginner(String nameMaster,int n){
        super(nameMaster,1,n);
    }
    @Override
    public boolean canService(int category, String serviceName){
            if (category==1) return true;
            return super.canService(category,serviceName);
        }
}
