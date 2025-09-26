import java.util.Random;

public class Main {
    public static int bossHealth = 700;
    public static int bossDamage = 50;
    public static String bossDefence;
    public static int roundNumber;
    public static String critMessage;

    // Герои:
    public static int[] heroesHealth = {290, 270, 250, 220, 400, 270, 300, 290};
    public static int[] heroesDamage = {20, 15, 10, 0, 10, 20, 0, 25};
    public static String[] heroesAttackType = {
            "Physical", "Magical", "Kinetic", "Medic", "Golem", "Lucky", "Witcher", "Thor"
    };

    public static boolean thorStun = false;
    public static boolean witcherUsed = false;

    public static void main(String[] args) {
        printStatistics();
        while (!isGameOver()) {
            playRound();
        }
    }

    public static boolean isGameOver() {
        if (bossHealth <= 0) {
            System.out.println("Heroes won!!!");
            return true;
        }
        boolean allHeroesDead = true;
        for (int health : heroesHealth) {
            if (health > 0) {
                allHeroesDead = false;
                break;
            }
        }
        if (allHeroesDead) {
            System.out.println("Boss won!!!");
            return true;
        }
        return false;
    }

    public static void chooseBossDefence() {
        Random random = new Random();
        int randomIndex = random.nextInt(3); // выбирает из первых 3 типов
        bossDefence = heroesAttackType[randomIndex];
    }

    public static void playRound() {
        roundNumber++;
        chooseBossDefence();
        bossAttacks();
        heroesAttack();
        specialAbilities();
        printStatistics();
    }

    public static void heroesAttack() {
        critMessage = null;
        for (int i = 0; i < heroesDamage.length; i++) {
            if (heroesHealth[i] > 0 && bossHealth > 0 && heroesDamage[i] > 0) {
                int damage = heroesDamage[i];
                if (bossDefence.equals(heroesAttackType[i])) {
                    Random random = new Random();
                    int coef = random.nextInt(9) + 2;
                    damage = damage * coef;
                    critMessage = heroesAttackType[i] + " Critical damage: " + damage;
                }
                bossHealth -= damage;
                if (bossHealth < 0) bossHealth = 0;
            }
        }
    }

    public static void bossAttacks() {
        if (thorStun) {
            System.out.println("Босс оглушён и пропускает раунд!");
            thorStun = false;
            return;
        }

        // Урон с учётом Lucky и Golem
        for (int i = 0; i < heroesHealth.length; i++) {
            if (heroesHealth[i] > 0) {
                boolean dodged = false;
                if (heroesAttackType[i].equals("Lucky")) {
                    Random random = new Random();
                    if (random.nextInt(100) < 25) {
                        dodged = true;
                        System.out.println("Lucky уклонился от удара босса!");
                    }
                }
                if (!dodged) {
                    heroesHealth[i] -= bossDamage;
                    if (heroesHealth[i] < 0) heroesHealth[i] = 0;
                }
            }
        }

        // Golem принимает часть урона
        int golemIndex = findHero("Golem");
        if (golemIndex != -1 && heroesHealth[golemIndex] > 0) {
            int shared = bossDamage / 5;
            for (int i = 0; i < heroesHealth.length; i++) {
                if (i != golemIndex && heroesHealth[i] > 0) {
                    heroesHealth[i] += shared; // вернули часть урона
                    heroesHealth[golemIndex] -= shared;
                    if (heroesHealth[golemIndex] < 0) heroesHealth[golemIndex] = 0;
                }
            }
        }
    }

    public static void specialAbilities() {
        // Medic лечит
        int medicIndex = findHero("Medic");
        if (medicIndex != -1 && heroesHealth[medicIndex] > 0) {
            for (int i = 0; i < heroesHealth.length; i++) {
                if (i != medicIndex && heroesHealth[i] > 0 && heroesHealth[i] < 100) {
                    heroesHealth[i] += 20;
                    System.out.println("Medic вылечил " + heroesAttackType[i] + " на 20 hp");
                    break;
                }
            }
        }

        // Witcher оживляет
        int witcherIndex = findHero("Witcher");
        if (witcherIndex != -1 && !witcherUsed && heroesHealth[witcherIndex] > 0) {
            for (int i = 0; i < heroesHealth.length; i++) {
                if (i != witcherIndex && heroesHealth[i] <= 0) {
                    heroesHealth[i] = heroesHealth[witcherIndex];
                    heroesHealth[witcherIndex] = 0;
                    witcherUsed = true;
                    System.out.println("Witcher пожертвовал собой и оживил " + heroesAttackType[i]);
                    break;
                }
            }
        }

        // Thor может оглушить
        int thorIndex = findHero("Thor");
        if (thorIndex != -1 && heroesHealth[thorIndex] > 0) {
            Random random = new Random();
            if (random.nextBoolean()) {
                thorStun = true;
                System.out.println("Thor оглушил босса!");
            }
        }
    }

    public static int findHero(String name) {
        for (int i = 0; i < heroesAttackType.length; i++) {
            if (heroesAttackType[i].equals(name)) return i;
        }
        return -1;
    }

    public static void printStatistics() {
        System.out.println("ROUND " + roundNumber + " ---------------");
        System.out.println("BOSS health: " + bossHealth
                + " damage: " + bossDamage
                + " defence: " + (bossDefence == null ? "No defence" : bossDefence));
        for (int i = 0; i < heroesHealth.length; i++) {
            System.out.println(heroesAttackType[i]
                    + " health: " + heroesHealth[i]
                    + " damage: " + heroesDamage[i]);
        }
        if (critMessage != null) {
            System.out.println(critMessage);

        }
    }
}
