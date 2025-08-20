# Social Network Analysis

This project is an implementation of a simplified social network graph builder in Java, inspired by analyzing Twitter data. The main goal is to approximate "influence" between users based on their interactions in tweets.

---

## Features

- **Guess Follows Graph**  
  Builds a directed graph of users inferred from tweets. If user `A` mentions user `B` in a tweet, then `A` is considered to "follow" or be influenced by `B`.

- **Influencers**  
  Returns a ranking of users in the network, sorted in descending order of how many followers they have.

---

## Key Classes & Methods

- **`Tweet`**  
  Represents an individual tweet with an ID, author, text, and timestamp.

- **`Extract`**  
  Provides helper functions, such as extracting all mentioned users from a list of tweets.

- **`SocialNetwork`**  
  - `guessFollowsGraph(List<Tweet> tweets)`:  
    Builds a map from user → set of users they follow.  
  - `influencers(Map<String, Set<String>> followsGraph)`:  
    Produces a list of usernames sorted by follower count.

---
