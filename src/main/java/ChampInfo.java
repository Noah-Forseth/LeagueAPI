public class ChampInfo {
    //This class houses the variables needed to store the API's response on a player's champion info
    int championId;
    int championLevel;
    int championPoints;
    public ChampInfo (int championId, int championLevel, int championPoints) {
        this.championId = championId;
        this.championLevel = championLevel;
        this.championPoints = championPoints;
    }
}
