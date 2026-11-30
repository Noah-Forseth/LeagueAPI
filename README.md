# LeagueAPI
League API is a program that helps League of Legends players scout their opponents or find info on player accounts.
The Problem: League of Legends players can gain an advantage by knowing more about their opponents. Important info like recent win or loss history, a player's favorite champion, and their current rank isn't displayed in the game loading screen. This program aims to help League of Legends players scope out their opponent by providing them with important information.

How it works: The program receives the Riot ID that the user inputs. It then sends a HTTP GET request to the Riot API, using the Riot ID and an API key. An important detail is that Riot provides free API keys for program development, but they expire every 24 hours. Users of this program will need to sign into the Riot Dev portal and generate their API key every 24 hours.
Riot then responds to the program with data in a Json format. The program uses Google Gson, a Java library that can convert Json data to useable variables, to find the variables within the Json data and store them in the appropriate data housing class. This process of converting Json data using Gson is used for all Riot API responses in this project.
Now that the program has the player info (most importantly, the puuid, which is a unique id that Riot assigns to every player. While players can change their Riot Id, they can never change their puuid).
The program then uses the puuid to request info from the Riot API on the three info sets needed: player rank, player champion mastery, and recent player match history.
First, the program finds player ranked info. Because Riot API responds with multiple sets of info for each gamemode in League of Legends, the program sifts through these sets to find the premier ranked mode, Ranked Solos or Duos 5v5. After the variables are assigned to the appropriate class using Google Gson, the program prints out a message to the user detailing ranked info.
Important info: champion refers to the playable characters that a player can select when loading into a new game. Different champions are played with and against differently.
The program then finds player champion mastery info, which is how the user can determine what their opponents favorite champion is. Riot API responds with multiple sets of info, but a player's highest played champion is always first, so the program doesn't have to sift through an array here. However, the Riot API does not respond with a readable champion name, and instead responds with a champion id. Riot does provide a data set called Data Dragon that can be used to grab current info about the game. The program does another request to Data Dragon to receive info needed to convert the champion id to a readable champion name. The program then sifts through every champion in the game and finds the champion that fits the id description, then produces a readable name.
The program then prints out a message to the user about a player's champion mastery info.
The program then works on finding the player's match info. First, the program finds the player's most recent 5 match Ids from an API call. Now that the program has the match Ids, it can do another API call to get the match data. The program does a separate call for each match, going through the loop five times. The match data response structure is a bit more complicated, and to match the Json structure, the program uses classes MatchHistory, which holds a MatchInfo object, which holds an array of Participant objects. The program then searches through the participant ids to find the player. It then accesses whether the player won or lost that match, and adds a count to the win or lose counters.
The info is then displayed to the user.
![LeagueAPI System Flowchart](docs/Updated_LeagueAPI_Flowchart.png)

Tech stack:
- Programming language Java 27
- Java Library Google Gson: a java library provided by Google that's used to convert Json data into useable variables.
- Java Library HTTP: used to send and receive info from the Riot API.
- Build tool Apache Maven: a build tool used to add Google Gson, as Gson is not part of the standard java library.
- Riot API: the Riot Games API that the program receives all of its information from.
- Data Dragon: a data set within Riot API that the program uses to convert champion ids to readable names
- Version control Git and Github
- No data storage used

Setup and Usage Instructions:
Needed components:
Java JDK 27, IntelliJ IDEA, a Riot Games account
1. Open a terminal. To find the folder easily, you may want to do cd Desktop, or whatever command will set your current directory to Desktop or an easily findable location
2. run git clone https://github.com/Noah-Forseth/LeagueAPI.git
3. Open the project folder in IntelliJ IDEA
4. Create your Riot API key. To do this, go to https://developer.riotgames.com/
   Now create a Riot games account or sign in. Normal Riot games accounts work, so if you have an account from playing League of  Legends or Valorant, that account works. Once you're signed in, click your profile in the top right corner and press dashboard. Now you should be able to see your API key; copy it if it's not expired or press regenerate API key at the bottom of the page to get a working key. Now that you have the API key copied, go into the project in IntelliJ IDEA. At the top of the screen, there is a box that is to the left of the green run button. It may either say Main or Current File, click on this box. Click on edit configurations from the dropdown menu. Now click the blue Add new run configuration button in the popup window. Chose application from the dropdown menu. This should create Application and its child Unnamed. First, rename Unnamed to Main. Then, click on the Main class box (specifically the list icon to the left of it), which should be red and empty, and select class Main. Leave Program Arguments and Working Directory unchanged. In the environment variables box, type RIOT_API_KEY=, then after the equals, copy and paste your valid Riot API key. Click Apply, then Run or Ok. The environment variable should now be configured.
5. Run the program. The program will ask you for a valid Riot ID. An important detail is that this program currently only supports Riot IDs from the Americas. An example run is input the ID Doublelift#NA01. The program will then display info about this player.
The example run might be different from what's in this ReadMe, because this program uses live data, and a professional player like Doublelift will likely have changing stats in the Riot API.
For the example run of inputting Doublelift#NA01, this will be the dialogue:
- Welcome to LeagueAPI, enter a Riot ID: Doublelift#NA01
- You are looking for Doublelift#NA01
- Doublelift is ranked CHALLENGER I with 2462 LP. Doublelift has 603 wins and 501 losses.
- Doublelift's favorite champion is Jinx, with Mastery Level 98 and 1052069 mastery points.
- Doublelift's most recent matches ended with 4 wins and 1 losses.
- Process finished with exit code 0
- Important note: Any other Riot Ids tested need to be in the Americas region.

Roadmap:
- [X] Setup Maven and Gson
- [X] Setup user input system
- [X] Create Riot API requests and receive responses
- [X] Use Gson to convert Riot responses to useable varibles
- [X] Retrieve and display player account information
- [X] Retrieve and display player ranked information
- [X] Setup Data Dragon dataset used to convert champion Ids to readable names
- [X] Retrieve and display player champion mastery information
- [X] Retrieve and display player match history information
- [X] Setup error handling for failed requests to Riot API

Demo Video:
https://drive.google.com/drive/folders/1sZHn20yBmdzUkPfpxYAJuvZcSCiE_TBR?usp=sharing
