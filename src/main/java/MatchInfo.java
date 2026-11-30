public class MatchInfo {
    //This class is created to match the Json data structure that Riot API returns when
    //dealing with match data. Without this class, the data structure would not be mirrored,
    //and Google Gson would get confused.
    Participant[] participants;
}
