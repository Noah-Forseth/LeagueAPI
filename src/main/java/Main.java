import java.io.IOException;
import java.util.Scanner;
import java.net.http.HttpClient;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import com.google.gson.Gson;
public class Main {
    public static void main(String[] args) {
        Gson gson = new Gson();
        HttpClient client = HttpClient.newBuilder()
                .build();

        String name = "";
        String tag = "";
        Scanner scanner = new Scanner(System.in);
        String ID;
        boolean run = true;
        while(run) {
            System.out.print("Welcome to LeagueAPI, enter a Riot ID: ");
            ID = scanner.nextLine();
            String[] array = ID.split("#");
            if(array.length == 2 && !array[0].equals("") && !array[1].equals("")) {
                run = false;
                name = array[0];
                tag = array[1];
                System.out.println("You are looking for " + ID);
            }
            else {
                System.out.println("Invalid Riot ID");
            }

        }
        //Create request and response variables
        HttpRequest playerRequest = HttpRequest.newBuilder()
                .uri(URI.create("https://americas.api.riotgames.com/riot/account/v1/accounts/by-riot-id/"+name+"/"+tag))
                .header("X-Riot-Token", System.getenv("RIOT_API_KEY"))
                .GET()
                .build();
        HttpRequest rankedRequest;
        HttpRequest champRequest;
        HttpResponse<String> playerResponse;
        HttpResponse<String> rankedResponse;
        HttpResponse<String> champResponse;
        HttpRequest champIdRequest  = HttpRequest.newBuilder()
                .uri(URI.create("https://ddragon.leagueoflegends.com/cdn/16.23.1/data/en_US/champion.json"))
                .GET()
                .build();
        HttpResponse<String> champIdResponse;

        try {
            //Receive basic info on player account, including the puuid needed to use the next API requests
            playerResponse = client.send(playerRequest, HttpResponse.BodyHandlers.ofString());
            Account account;
            if (playerResponse.statusCode() == 200) {
                account = gson.fromJson(playerResponse.body(), Account.class);
            } else {
                System.out.println("Error code received from Riot API " +
                        "when attempting to access player info: " + playerResponse.statusCode());
                return;
            }

            //Receive info on ranked status of player account
            rankedRequest = HttpRequest.newBuilder()
                    .uri(URI.create("https://na1.api.riotgames.com/lol/league/v4/entries/by-puuid/" + account.puuid))
                    .header("X-Riot-Token", System.getenv("RIOT_API_KEY"))
                    .GET()
                    .build();
            rankedResponse = client.send(rankedRequest, HttpResponse.BodyHandlers.ofString());
            //API returns an array, which is a single player's multiple ranked statuses for each gamemode.
            //The for loop finds the main competitive gamemode, ranked solo or duo 5v5.
            RankedInfo[] rankedInfoArray;
            if (rankedResponse.statusCode() == 200) {
                rankedInfoArray = gson.fromJson(rankedResponse.body(), RankedInfo[].class);
            } else {
                System.out.println("Error code received from Riot API " +
                        "when attempting to access ranked info: " + rankedResponse.statusCode());
                return;
            }
            for (int i = 0; i < rankedInfoArray.length; i++) {
                if (rankedInfoArray[i].queueType.equals("RANKED_SOLO_5x5")) {
                    System.out.println(name + " is ranked " + rankedInfoArray[i].tier + " " + rankedInfoArray[i].rank
                    + " with " + rankedInfoArray[i].leaguePoints + " LP. " + name + " has " + rankedInfoArray[i].wins
                    + " wins and " + rankedInfoArray[i].losses + " losses.");
                }
            }

            //Receive data used to get champion names from their ids
            //(this is to make the output readable, as without it, the user would have to know which champion id corresponds to
            // which playable character)
            champIdResponse = client.send(champIdRequest, HttpResponse.BodyHandlers.ofString());
            ChampionData championData;
            if (champIdResponse.statusCode() == 200) {
                championData = gson.fromJson(champIdResponse.body(), ChampionData.class);
            } else {
                System.out.println("Error code received from Riot API " +
                        "when attempting to access general champion data: " + champIdResponse.statusCode());
                return;
            }

            //Request and receive data on the player's champion mastery (used to determine favorite champion)
            champRequest = HttpRequest.newBuilder()
                    .uri(URI.create("https://na1.api.riotgames.com/lol/champion-mastery/v4/champion-masteries/by-puuid/" + account.puuid))
                    .header("X-Riot-Token", System.getenv("RIOT_API_KEY"))
                    .GET()
                    .build();
            champResponse = client.send(champRequest, HttpResponse.BodyHandlers.ofString());
            ChampInfo[] champInfoArray;
            if (champResponse.statusCode() == 200) {
                champInfoArray = gson.fromJson(champResponse.body(), ChampInfo[].class);
            } else {
                System.out.println("Error code received from Riot API " +
                        "when attempting to access player champion data: " + champResponse.statusCode());
                return;
            }

            //Find champion ids that match, then assign championName the searched for name
            String championName = "Unknown";
            for (Champion champion : championData.data.values()) {
                if (Integer.parseInt(champion.key) == champInfoArray[0].championId) {
                    championName = champion.name;
                    break;
                }
            }
            System.out.println(name + "'s favorite champion is " + championName + ", with Mastery Level "
                    + champInfoArray[0].championLevel + " and " + champInfoArray[0].championPoints + " mastery points.");
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }

    }
}