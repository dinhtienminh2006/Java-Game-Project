import java.util.*;

public class GuessingNumberGame {
    public static int getRandomNumber(){
        int min = 1; //Minimum range
        int max = 100; //Maximum range

        //Generate a random number in the range [min, max]
        Random random = new Random();
        int randNumber = random.nextInt((max - min) + 1) + min;
        return randNumber;
    }

    //Method to give a hint 
    public static String giveHint(int number, int guess) {
        if (guess > number + 10 || guess < number - 10){
            return "Cold";
        } else if (guess == number + 10 || guess == number - 10){
            return "Hot";
        } else {
            return "Right";
        }
    }

    //Method to run the game
    public static void runGuess(){
        int secretNumber = getRandomNumber();
        Scanner input = new Scanner(System.in);

        while (true) {
            System.out.print("Enter a number between 1 and 100: ");
            int userGuess = input.nextInt();

            String hint = giveHint(secretNumber, userGuess);
            if (hint.equals("Right")){
                System.out.println("You guess it Right!");
                break;
            } else {
                System.out.println(hint);
            }
        }
        input.close();
    }

    public static void main(String[] args){
        runGuess();
    }
}
