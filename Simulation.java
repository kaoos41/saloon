package saloon;
import java.util.ArrayList;
import java.util.Random;

public class Simulation {
    public ArrayList<Service> allServices;
    public ArrayList<ArrayList<Client>> queues;
    public ArrayList<Barber> barbers;
    public int totalMoney;
    public int leftRegular;
    public int leftRandom;
    public Random rand;
    public ArrayList<Integer> waitTimes;
    public int incomeBasic;
    public int incomeNormal;
    public int incomeHard;
    public int incomeNoStandard;
    public int[] withoutWork;
    public int totalDays;

    public Simulation() {
        barbers = new ArrayList<>();
        allServices = new ArrayList<>();
        rand = new Random();
        queues = new ArrayList<>();
        waitTimes = new ArrayList<>();
        createAllBarbers();
        createService();
        createQueues();
        incomeBasic = 0;
        incomeHard = 0;
        incomeNormal = 0;
        incomeNoStandard = 0;
        withoutWork = new int[barbers.size()];
    }

    private void createService() {
        allServices.add(new Service("Стрижка простая", "базовая", 500, 20));
        allServices.add(new Service("Бритье", "базовая", 300, 15));
        allServices.add(new Service("Стрижка модельная", "обычная", 800, 30));
        allServices.add(new Service("Тонирование", "обычная", 1000, 40));
        allServices.add(new Service("Химическая завивка", "сложная", 2000, 90));
        allServices.add(new Service("Сложное окрашивание", "сложная", 3000, 120));
        allServices.add(new Service("Дизайн бороды", "нестандартная", 800, 30));
        allServices.add(new Service("Афрокосички", "нестандартная", 4000, 180));
    }

    private void createAllBarbers() {
        barbers.add(new Beginner("Анна", 0));
        barbers.add(new Beginner("Елена", 1));

        Expert sergey = new Expert("Сергей", 2);
        sergey.addNameService("Тонирование");
        barbers.add(sergey);

        Expert alex = new Expert("Алекс", 3);
        alex.addNameService("Стрижка модельная");
        barbers.add(alex);

        Master lukas = new Master("Лукас", 2);
        lukas.addNameService("Химическая завивка");
        lukas.addNameService("Дизайн бороды");
        barbers.add(lukas);

        Master darya = new Master("Дарья", 1);
        darya.addNameService("Афрокосички");
        darya.addNameService("Сложное окрашивание");
        barbers.add(darya);
    }

    private void createQueues() {
        for (int i = 0; i < barbers.size(); i++) {
            queues.add(new ArrayList<>());
        }
    }

    private Service findService(String name) {
        for (int i = 0; i < allServices.size(); i++) {
            if (allServices.get(i).getNameHaircut().equals(name)) {
                return allServices.get(i);
            }
        }
        return null;
    }

    private void generateClient(int minute) {
        Service s = allServices.get(rand.nextInt(allServices.size()));
        int needLvl = rand.nextInt(3) + 1;
        String type;
        if (rand.nextInt(100) < 70) {
            type = "Случайный";
        } else {
            type = "Постоянный";
        }
        Client client = new Client(s.getNameHaircut());
        client.setArriveTime(minute);
        for (int i = 0; i < barbers.size(); i++) {
            Barber b = barbers.get(i);
            if (b.isWorkingToday && b.getLvl() >= needLvl && b.canService(s.getCutNum(), s.getNameHaircut())) {
                queues.get(i).add(client);
                return;
            }
        }
        if (type.equals("Постоянный")) {
            leftRegular++;
        } else {
            leftRandom++;
        }
    }

    public void start(int days) {
        this.totalDays = days;
        for (int day = 0; day < days; day++) {
            for (int i = 0; i < barbers.size(); i++) {
                Barber b = barbers.get(i);
                b.isWorkingToday = b.isWorkingToday(day);
                b.busyUntil = 0;
            }
            for (int minute = 0; minute < 600; minute++) {
                if (minute % 15 == 0) {
                    generateClient(minute);
                }

                for (int i = 0; i < barbers.size(); i++) {
                    Barber b = barbers.get(i);
                    ArrayList<Client> q = queues.get(i);
                    if (b.isWorkingToday && b.busyUntil <= minute && !q.isEmpty()) {
                        Client nextClient = q.get(0);
                        q.remove(0);
                        Service s = findService(nextClient.getNameHaircut());
                        if (s != null) {
                            nextClient.setStartService(minute);
                            b.busyUntil = minute + s.getTimeService();
                            String cut = s.getCategory();
                            if(cut.equals("базовая")) {
                                incomeBasic += s.getCostService();
                            }
                            else if (cut.equals("обычная")) {
                                incomeNormal += s.getCostService();
                            }
                            else if (cut.equals("сложная")) {
                                incomeHard += s.getCostService();
                            }
                            else if (cut.equals("нестандартная")) {
                                incomeNoStandard += s.getCostService();
                            }
                            b.income += s.getCostService();
                            totalMoney += s.getCostService();
                            waitTimes.add(nextClient.getWaitTime());
                        }
                    }
                }
                for (int i = 0; i < barbers.size(); i++) {
                    Barber b = barbers.get(i);
                    if (b.isWorkingToday && b.busyUntil <= minute) {
                        withoutWork[i]++;
                    }
                }
            }
        }
        printReport();
    }

    public void printReport() {
        System.out.println("Общая выручка " + totalMoney + " руб.");

        int sum = 0;
        for (int i = 0; i < waitTimes.size(); i++) {
            sum += waitTimes.get(i);
        }
        double avg = 0;
        if (waitTimes.size() > 0) {
            avg = (double) sum / waitTimes.size();
        }
        System.out.println("Среднее время ожидания " + String.format("%.2f", avg) + " мин.");
        System.out.println("Ушло постоянных " + leftRegular);
        System.out.println("Ушло случайных " + leftRandom);

        int beginnerIncome = 0;
        int expertIncome = 0;
        int masterIncome = 0;
        for(int i = 0; i < barbers.size(); i++) {
            Barber b = barbers.get(i);
            if (b.getLvl() == 1) {
                beginnerIncome += b.getIncome();
            } else if (b.getLvl() == 2) {
                expertIncome += b.getIncome();
            } else {
                masterIncome += b.getIncome();
            }
        }
        System.out.println("Начинающие: " + beginnerIncome + " руб.");
        System.out.println("Опытные: " + expertIncome + " руб.");
        System.out.println("Мастера: " + masterIncome + " руб.");

        System.out.println("Выручка по типам: базовая " + incomeBasic + ", обычная " + incomeNormal + ", сложная " + incomeHard + ", нестандартная " + incomeNoStandard);
        System.out.println("Всего обслужено клиентов: " + waitTimes.size());

        System.out.print("Среднее время простоя: ");
        for (int i = 0; i < barbers.size(); i++) {
            Barber b = barbers.get(i);
            System.out.print(b.getNameMaster() + " " + (withoutWork[i] / totalDays) + " мин в день. ");
        }
        System.out.println();

        int incomeWithNoStandard = 0;
        int incomeWithoutNoStandard = 0;
        for (int i = 0; i < barbers.size(); i++) {
            Barber b = barbers.get(i);
            boolean hasNoStandard = false;
            for (int j = 0; j < b.services.size(); j++) {
                String serviceName = b.services.get(j);
                Service s = findService(serviceName);
                if (s != null && s.getCategory().equals("нестандартная")) {
                    hasNoStandard = true;
                    break;
                }
            }
            if (hasNoStandard) {
                incomeWithNoStandard += b.getIncome();
            } else {
                incomeWithoutNoStandard += b.getIncome();
            }
        }
        System.out.println("Выручка владеющих нестандартными услугами: " + incomeWithNoStandard);
        System.out.println("Выручка не владеющих: " + incomeWithoutNoStandard);
        System.out.println("Разница: " + Math.abs(incomeWithNoStandard - incomeWithoutNoStandard));

        System.out.println("Выручка по парикмахерам:");
        for (int i = 0; i < barbers.size(); i++) {
            Barber b = barbers.get(i);
            System.out.println(b.getNameMaster() + ": " + b.income + " руб.");
        }
    }

}

