public class Account {
    //This class houses the variables needed to store the API's response on a player's account
    String puuid;
    String gameName;
    String tagLine;
    public Account (String puuid, String gameName, String tagLine) {
        this.puuid = puuid;
        this.gameName = gameName;
        this.tagLine = tagLine;
    }
}
