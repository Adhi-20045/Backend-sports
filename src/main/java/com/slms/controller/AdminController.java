package com.slms.controller;

import com.slms.dto.MatchRequest;
import com.slms.dto.TeamRequest;
import com.slms.dto.VenueRequest;
import com.slms.entity.League;
import com.slms.entity.Match;
import com.slms.entity.Team;
import com.slms.entity.User;
import com.slms.entity.Venue;
import com.slms.service.LeagueService;
import com.slms.service.TeamService;
import com.slms.service.MatchService;
import com.slms.service.UserService;
import com.slms.service.VenueService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private LeagueService leagueService;

    @Autowired
    private TeamService teamService;

    @Autowired
    private UserService userService;

    @Autowired
    private MatchService matchService;

    @Autowired
    private VenueService venueService;

    // Dashboard endpoints
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        
        // Statistics
        dashboard.put("totalUsers", userService.findAll().size());
        dashboard.put("totalLeagues", leagueService.findAll().size());
        dashboard.put("totalTeams", teamService.findAll().size());
        dashboard.put("activeLeagues", leagueService.findByStatus(League.LeagueStatus.ACTIVE).size());
        
        // User counts by role
        dashboard.put("adminCount", userService.countByRole(User.Role.ADMIN));
        dashboard.put("managerCount", userService.countByRole(User.Role.TEAM_MANAGER));
        dashboard.put("playerCount", userService.countByRole(User.Role.PLAYER));
        dashboard.put("fanCount", userService.countByRole(User.Role.FAN));
        
        return ResponseEntity.ok(dashboard);
    }

    // League Management
    @GetMapping("/leagues")
    public ResponseEntity<Page<League>> getLeagues(Pageable pageable) {
        return ResponseEntity.ok(leagueService.findAll(pageable));
    }

    @PostMapping("/leagues")
    public ResponseEntity<League> createLeague(@RequestBody League league) {
        League savedLeague = leagueService.save(league);
        return ResponseEntity.ok(savedLeague);
    }

    @PutMapping("/leagues/{id}")
    public ResponseEntity<League> updateLeague(@PathVariable Long id, @RequestBody League league) {
        league.setId(id);
        League updatedLeague = leagueService.update(league);
        return ResponseEntity.ok(updatedLeague);
    }

    @DeleteMapping("/leagues/{id}")
    public ResponseEntity<?> deleteLeague(@PathVariable Long id) {
        leagueService.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/leagues/{id}/status")
    public ResponseEntity<?> updateLeagueStatus(@PathVariable Long id, @RequestParam League.LeagueStatus status) {
        leagueService.updateLeagueStatus(id, status);
        return ResponseEntity.ok().build();
    }

    // User Management
    @GetMapping("/users")
    public ResponseEntity<Page<User>> getUsers(Pageable pageable) {
        return ResponseEntity.ok(userService.findAll(pageable));
    }

    @GetMapping("/users/role/{role}")
    public ResponseEntity<List<User>> getUsersByRole(@PathVariable User.Role role) {
        return ResponseEntity.ok(userService.findByRole(role));
    }

    @PutMapping("/users/{id}/status")
    public ResponseEntity<?> updateUserStatus(@PathVariable Long id, @RequestParam User.UserStatus status) {
        userService.updateUserStatus(id, status);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        userService.deleteById(id);
        return ResponseEntity.ok().build();
    }

    // Team Management
    @GetMapping("/teams")
    public ResponseEntity<Page<Team>> getTeams(Pageable pageable) {
        return ResponseEntity.ok(teamService.findAll(pageable));
    }

    @PostMapping("/teams")
    public ResponseEntity<Team> createTeam(@Valid @RequestBody TeamRequest request) {
        Team team = applyTeamRequest(new Team(), request);
        return ResponseEntity.ok(teamService.save(team));
    }

    @PutMapping("/teams/{id}")
    public ResponseEntity<Team> updateTeam(@PathVariable Long id, @Valid @RequestBody TeamRequest request) {
        Team existing = teamService.findById(id)
                .orElseThrow(() -> new RuntimeException("Team not found"));
        Team updated = applyTeamRequest(existing, request);
        updated.setId(id);
        return ResponseEntity.ok(teamService.save(updated));
    }

    @DeleteMapping("/teams/{id}")
    public ResponseEntity<?> deleteTeam(@PathVariable Long id) {
        teamService.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/teams/league/{leagueId}")
    public ResponseEntity<List<Team>> getTeamsByLeague(@PathVariable Long leagueId) {
        return ResponseEntity.ok(teamService.findByLeagueId(leagueId));
    }

    @PutMapping("/teams/{id}/status")
    public ResponseEntity<?> updateTeamStatus(@PathVariable Long id, @RequestParam Team.TeamStatus status) {
        teamService.updateTeamStatus(id, status);
        return ResponseEntity.ok().build();
    }

    // Match Management
    @GetMapping("/matches")
    public ResponseEntity<Page<Match>> getMatches(Pageable pageable) {
        return ResponseEntity.ok(matchService.findAll(pageable));
    }

    @PostMapping("/matches")
    public ResponseEntity<Match> createMatch(@Valid @RequestBody MatchRequest request) {
        Match match = applyMatchRequest(new Match(), request);
        return ResponseEntity.ok(matchService.save(match));
    }

    @PutMapping("/matches/{id}")
    public ResponseEntity<Match> updateMatch(@PathVariable Long id, @Valid @RequestBody MatchRequest request) {
        Match existing = matchService.findById(id)
                .orElseThrow(() -> new RuntimeException("Match not found"));
        Match updated = applyMatchRequest(existing, request);
        updated.setId(id);
        return ResponseEntity.ok(matchService.save(updated));
    }

    @PutMapping("/matches/{id}/status")
    public ResponseEntity<?> updateMatchStatus(@PathVariable Long id, @RequestParam Match.MatchStatus status) {
        matchService.updateMatchStatus(id, status);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/matches/{id}")
    public ResponseEntity<?> deleteMatch(@PathVariable Long id) {
        matchService.deleteById(id);
        return ResponseEntity.ok().build();
    }

    // Venue Management
    @GetMapping("/venues")
    public ResponseEntity<Page<Venue>> getVenues(Pageable pageable) {
        return ResponseEntity.ok(venueService.findAll(pageable));
    }

    @PostMapping("/venues")
    public ResponseEntity<Venue> createVenue(@Valid @RequestBody VenueRequest request) {
        Venue venue = applyVenueRequest(new Venue(), request);
        return ResponseEntity.ok(venueService.save(venue));
    }

    @PutMapping("/venues/{id}")
    public ResponseEntity<Venue> updateVenue(@PathVariable Long id, @Valid @RequestBody VenueRequest request) {
        Venue existing = venueService.findById(id)
                .orElseThrow(() -> new RuntimeException("Venue not found"));
        Venue updated = applyVenueRequest(existing, request);
        updated.setId(id);
        return ResponseEntity.ok(venueService.save(updated));
    }

    @DeleteMapping("/venues/{id}")
    public ResponseEntity<?> deleteVenue(@PathVariable Long id) {
        venueService.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/search/venues")
    public ResponseEntity<List<Venue>> searchVenues(@RequestParam String keyword) {
        return ResponseEntity.ok(venueService.searchVenues(keyword));
    }

    // System Configuration
    @GetMapping("/system/stats")
    public ResponseEntity<Map<String, Object>> getSystemStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // League statistics by sport type
        for (League.SportType sportType : League.SportType.values()) {
            stats.put(sportType.name() + "_leagues", 
                leagueService.countBySportTypeAndStatus(sportType, League.LeagueStatus.ACTIVE));
        }
        
        return ResponseEntity.ok(stats);
    }

    // Search functionality
    @GetMapping("/search/users")
    public ResponseEntity<List<User>> searchUsers(@RequestParam String keyword) {
        return ResponseEntity.ok(userService.searchUsers(keyword));
    }

    @GetMapping("/search/leagues")
    public ResponseEntity<List<League>> searchLeagues(@RequestParam String keyword) {
        return ResponseEntity.ok(leagueService.searchLeagues(keyword));
    }

    @GetMapping("/search/teams")
    public ResponseEntity<List<Team>> searchTeams(@RequestParam String keyword) {
        return ResponseEntity.ok(teamService.searchTeams(keyword));
    }

    private League resolveLeague(Long id) {
        return leagueService.findById(id)
                .orElseThrow(() -> new RuntimeException("League not found"));
    }

    private Team resolveTeam(Long id) {
        return teamService.findById(id)
                .orElseThrow(() -> new RuntimeException("Team not found"));
    }

    private Venue resolveVenue(Long id) {
        return venueService.findById(id)
                .orElseThrow(() -> new RuntimeException("Venue not found"));
    }

    private User resolveUser(Long id) {
        return userService.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private Team applyTeamRequest(Team team, TeamRequest request) {
        team.setName(request.getName());
        team.setLeague(resolveLeague(request.getLeagueId()));
        team.setStatus(request.getStatus());
        team.setFoundedYear(request.getFoundedYear());
        team.setHomeVenue(request.getHomeVenue());
        team.setLogo(request.getLogo());
        if (request.getManagerId() != null) {
            team.setManager(resolveUser(request.getManagerId()));
        } else {
            team.setManager(null);
        }
        return team;
    }

    private Match applyMatchRequest(Match match, MatchRequest request) {
        match.setLeague(resolveLeague(request.getLeagueId()));
        match.setHomeTeam(resolveTeam(request.getHomeTeamId()));
        match.setAwayTeam(resolveTeam(request.getAwayTeamId()));
        match.setVenue(resolveVenue(request.getVenueId()));
        match.setMatchDate(request.getMatchDate());
        match.setReferee(request.getReferee());
        match.setStatus(request.getStatus());
        return match;
    }

    private Venue applyVenueRequest(Venue venue, VenueRequest request) {
        venue.setName(request.getName());
        venue.setAddress(request.getAddress());
        venue.setCapacity(request.getCapacity());
        venue.setFacilities(request.getFacilities());
        venue.setCoordinates(request.getCoordinates());
        return venue;
    }
}