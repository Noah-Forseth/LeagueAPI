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
        HttpRequest matchIdRequest;
        HttpResponse<String> matchIdResponse;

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

            //Match history section. First, the 5 matchIds must be found using the Riot API.
            matchIdRequest  = HttpRequest.newBuilder()
                    .uri(URI.create("https://americas.api.riotgames.com/lol/match/v5/matches/by-puuid/" + account.puuid + "/ids?start=0&count=5"))
                    .header("X-Riot-Token", System.getenv("RIOT_API_KEY"))
                    .GET()
                    .build();
            matchIdResponse = client.send(matchIdRequest, HttpResponse.BodyHandlers.ofString());
            String[] matchIdArray;
            if (matchIdResponse.statusCode() == 200) {
                matchIdArray = gson.fromJson(matchIdResponse.body(), String[].class);
            } else {
                System.out.println("Error code received from Riot API " +
                        "when attempting to access player match id data: " + matchIdResponse.statusCode());
                return;
            }
            //A for loop is set up to go through each matchId. For each matchId a new request and response is created.
            //This exchange gives the program the actual match data.
            int winCount = 0;
            int lossCount = 0;
            for(String match : matchIdArray) {
                HttpRequest matchRequest  = HttpRequest.newBuilder()
                        .uri(URI.create("https://americas.api.riotgames.com/lol/match/v5/matches/" + match))
                        .header("X-Riot-Token", System.getenv("RIOT_API_KEY"))
                        .GET()
                        .build();
                HttpResponse<String> matchResponse = client.send(matchRequest,  HttpResponse.BodyHandlers.ofString());
                //The program now has the data for a single match. It uses a for loop to go through each participant
                //in that match and find the one that matches the player. It then checks whether that player
                //won or lost, and counts it
                if (matchResponse.statusCode() == 200) {
                    MatchHistory matchHistory = gson.fromJson(matchResponse.body(), MatchHistory.class);
                    for (Participant participant : matchHistory.info.participants) {
                        if (participant.puuid.equals(account.puuid)) {
                            if(participant.win) {
                                winCount++;
                            } else {
                                lossCount++;
                            }
                        }
                    }
                } else {
                    System.out.println("Error code received from Riot API " +
                            "when attempting to access player match data: " + matchResponse.statusCode());
                    return;
                }
            }
            System.out.println(name + "'s most recent matches ended with " + winCount +
                    " wins and " + lossCount + " losses.");
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }

    }
}