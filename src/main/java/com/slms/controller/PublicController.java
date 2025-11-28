package com.slms.controller;

import com.slms.entity.League;
import com.slms.entity.Team;
import com.slms.entity.Match;
import com.slms.entity.Venue;
import com.slms.entity.User;
import com.slms.service.LeagueService;
import com.slms.service.TeamService;
import com.slms.service.MatchService;
import com.slms.service.VenueService;
import com.slms.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Comparator;

@RestController
@RequestMapping("/public")
public class PublicController {

    @Autowired
    private LeagueService leagueService;

    @Autowired
    private TeamService teamService;

    @Autowired
    private VenueService venueService;

    @Autowired
    private UserService userService;

    @Autowired
    private MatchService matchService;

    // Debug endpoint to check if users exist
    @GetMapping("/debug/users")
    public ResponseEntity<Map<String, Object>> debugUsers() {
        Map<String, Object> response = new HashMap<>();
        response.put("totalUsers", userService.findAll().size());
        response.put("adminExists", userService.findByUsername("admin").isPresent());
        response.put("managerExists", userService.findByUsername("manager").isPresent());
        response.put("playerExists", userService.findByUsername("player").isPresent());
        response.put("fanExists", userService.findByUsername("fan").isPresent());
        
        List<User> allUsers = userService.findAll();
        response.put("usernames", allUsers.stream().map(User::getUsername).toList());
        
        return ResponseEntity.ok(response);
    }

    // Public League Information
    @GetMapping("/leagues")
    public ResponseEntity<List<League>> getActiveLeagues() {
        return ResponseEntity.ok(leagueService.findByStatus(League.LeagueStatus.ACTIVE));
    }

    @GetMapping("/leagues/{id}")
    public ResponseEntity<League> getLeague(@PathVariable Long id) {
        return leagueService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/leagues/current")
    public ResponseEntity<List<League>> getCurrentLeagues() {
        return ResponseEntity.ok(leagueService.findCurrentLeagues());
    }

    @GetMapping("/leagues/sport/{sportType}")
    public ResponseEntity<List<League>> getLeaguesBySport(@PathVariable League.SportType sportType) {
        return ResponseEntity.ok(leagueService.findBySportType(sportType));
    }

    // Public Team Information
    @GetMapping("/teams")
    public ResponseEntity<Page<Team>> getTeams(Pageable pageable) {
        return ResponseEntity.ok(teamService.findAll(pageable));
    }

    @GetMapping("/teams/{id}")
    public ResponseEntity<Team> getTeam(@PathVariable Long id) {
        return teamService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/teams/league/{leagueId}")
    public ResponseEntity<List<Team>> getTeamsByLeague(@PathVariable Long leagueId) {
        return ResponseEntity.ok(teamService.findByLeagueId(leagueId));
    }

    @GetMapping("/teams/search")
    public ResponseEntity<List<Team>> searchTeams(@RequestParam String keyword) {
        return ResponseEntity.ok(teamService.searchTeams(keyword));
    }

    // Public Venue Information
    @GetMapping("/venues")
    public ResponseEntity<List<Venue>> getVenues() {
        return ResponseEntity.ok(venueService.findAll());
    }

    @GetMapping("/venues/{id}")
    public ResponseEntity<Venue> getVenue(@PathVariable Long id) {
        return venueService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/venues/search")
    public ResponseEntity<List<Venue>> searchVenues(@RequestParam String keyword) {
        return ResponseEntity.ok(venueService.searchVenues(keyword));
    }

    // Public Statistics
    @GetMapping("/stats/leagues")
    public ResponseEntity<Long> getTotalLeagues() {
        return ResponseEntity.ok((long) leagueService.findAll().size());
    }

    @GetMapping("/stats/teams")
    public ResponseEntity<Long> getTotalTeams() {
        return ResponseEntity.ok((long) teamService.findAll().size());
    }

    // Public Match Information
    @GetMapping("/matches/upcoming")
    public ResponseEntity<List<Match>> getUpcomingMatches() {
        return ResponseEntity.ok(matchService.findUpcomingMatches());
    }

    @GetMapping("/matches/live")
    public ResponseEntity<List<Match>> getLiveMatches() {
        return ResponseEntity.ok(matchService.findLiveMatches());
    }

    @GetMapping("/matches/{id}")
    public ResponseEntity<Match> getMatch(@PathVariable Long id) {
        return matchService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/matches/league/{leagueId}")
    public ResponseEntity<List<Match>> getMatchesByLeague(@PathVariable Long leagueId) {
        return ResponseEntity.ok(matchService.findByLeagueId(leagueId));
    }

    // Public Standings
    @GetMapping("/standings/league/{leagueId}")
    public ResponseEntity<List<Map<String, Object>>> getLeagueStandings(@PathVariable Long leagueId) {
        List<Match> matches = matchService.findByLeagueId(leagueId);
        List<Team> teams = teamService.findByLeagueId(leagueId);
        
        // Calculate standings from match results
        Map<Long, Map<String, Object>> standingsMap = new HashMap<>();
        
        // Initialize standings for each team
        for (Team team : teams) {
            Map<String, Object> teamStats = new HashMap<>();
            teamStats.put("teamId", team.getId());
            teamStats.put("teamName", team.getName());
            teamStats.put("played", 0);
            teamStats.put("won", 0);
            teamStats.put("drawn", 0);
            teamStats.put("lost", 0);
            teamStats.put("goalsFor", 0);
            teamStats.put("goalsAgainst", 0);
            teamStats.put("goalDifference", 0);
            teamStats.put("points", 0);
            standingsMap.put(team.getId(), teamStats);
        }
        
        // Process completed matches
        for (Match match : matches) {
            if (match.getStatus() == Match.MatchStatus.FULL_TIME && 
                match.getHomeTeam() != null && match.getAwayTeam() != null) {
                
                Long homeTeamId = match.getHomeTeam().getId();
                Long awayTeamId = match.getAwayTeam().getId();
                
                if (!standingsMap.containsKey(homeTeamId) || !standingsMap.containsKey(awayTeamId)) {
                    continue;
                }
                
                Map<String, Object> homeStats = standingsMap.get(homeTeamId);
                Map<String, Object> awayStats = standingsMap.get(awayTeamId);
                
                int homeScore = match.getHomeScore() != null ? match.getHomeScore() : 0;
                int awayScore = match.getAwayScore() != null ? match.getAwayScore() : 0;
                
                // Update played
                homeStats.put("played", (int)homeStats.get("played") + 1);
                awayStats.put("played", (int)awayStats.get("played") + 1);
                
                // Update goals
                homeStats.put("goalsFor", (int)homeStats.get("goalsFor") + homeScore);
                homeStats.put("goalsAgainst", (int)homeStats.get("goalsAgainst") + awayScore);
                awayStats.put("goalsFor", (int)awayStats.get("goalsFor") + awayScore);
                awayStats.put("goalsAgainst", (int)awayStats.get("goalsAgainst") + homeScore);
                
                // Update results
                if (homeScore > awayScore) {
                    homeStats.put("won", (int)homeStats.get("won") + 1);
                    homeStats.put("points", (int)homeStats.get("points") + 3);
                    awayStats.put("lost", (int)awayStats.get("lost") + 1);
                } else if (homeScore < awayScore) {
                    awayStats.put("won", (int)awayStats.get("won") + 1);
                    awayStats.put("points", (int)awayStats.get("points") + 3);
                    homeStats.put("lost", (int)homeStats.get("lost") + 1);
                } else {
                    homeStats.put("drawn", (int)homeStats.get("drawn") + 1);
                    homeStats.put("points", (int)homeStats.get("points") + 1);
                    awayStats.put("drawn", (int)awayStats.get("drawn") + 1);
                    awayStats.put("points", (int)awayStats.get("points") + 1);
                }
                
                // Update goal difference
                homeStats.put("goalDifference", (int)homeStats.get("goalsFor") - (int)homeStats.get("goalsAgainst"));
                awayStats.put("goalDifference", (int)awayStats.get("goalsFor") - (int)awayStats.get("goalsAgainst"));
            }
        }
        
        // Sort by points, then goal difference, then goals for
        List<Map<String, Object>> standings = standingsMap.values().stream()
            .sorted(Comparator
                .comparing((Map<String, Object> s) -> (int)s.get("points")).reversed()
                .thenComparing((Map<String, Object> s) -> (int)s.get("goalDifference")).reversed()
                .thenComparing((Map<String, Object> s) -> (int)s.get("goalsFor")).reversed()
            )
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(standings);
    }
}