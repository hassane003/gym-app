package org.example.gym_app.resource;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.gym_app.model.Member;
import org.example.gym_app.model.MemberBadge;
import org.example.gym_app.model.MemberPoints;
import org.example.gym_app.service.GamificationService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Resource pour gamification (points, badges, leaderboard)
 */
@Path("/gamification")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class GamificationResource {

    @Inject
    private EntityManager em;

    @Inject
    private GamificationService gamificationService;

    /**
     * Récupérer les points d'un membre
     */
    @GET
    @Path("points/{memberId}")
    public Response getMemberPoints(@PathParam("memberId") Long memberId) {
        try {
            Member member = em.find(Member.class, memberId);
            if (member == null) {
                return Response.status(404).entity("Member not found").build();
            }

            MemberPoints points = gamificationService.getOrCreateMemberPoints(member);
            return Response.ok(points).build();
        } catch (Exception e) {
            return Response.status(500).entity("Error: " + e.getMessage()).build();
        }
    }

    /**
     * Récupérer les badges d'un membre
     */
    @GET
    @Path("badges/{memberId}")
    public Response getMemberBadges(@PathParam("memberId") Long memberId) {
        try {
            Member member = em.find(Member.class, memberId);
            if (member == null) {
                return Response.status(404).entity("Member not found").build();
            }

            List<MemberBadge> badges = gamificationService.getMemberBadges(member);
            return Response.ok(badges).build();
        } catch (Exception e) {
            return Response.status(500).entity("Error: " + e.getMessage()).build();
        }
    }

    /**
     * Ajouter des points manuellement (admin)
     */
    @POST
    @Path("points/{memberId}/add")
    @Transactional
    public Response addPoints(@PathParam("memberId") Long memberId, AddPointsRequest request) {
        try {
            Member member = em.find(Member.class, memberId);
            if (member == null) {
                return Response.status(404).entity("Member not found").build();
            }

            MemberPoints points = gamificationService.getOrCreateMemberPoints(member);
            points.addPoints(request.points);
            em.merge(points);

            gamificationService.checkAndAwardBadges(member);

            return Response.ok(points).build();
        } catch (Exception e) {
            return Response.status(500).entity("Error: " + e.getMessage()).build();
        }
    }

    /**
     * Leaderboard (top membres par points)
     */
    @GET
    @Path("leaderboard")
    public Response getLeaderboard(@QueryParam("limit") @DefaultValue("10") int limit) {
        try {
            List<MemberPoints> leaderboard = gamificationService.getLeaderboard(limit);
            return Response.ok(leaderboard).build();
        } catch (Exception e) {
            return Response.status(500).entity("Error: " + e.getMessage()).build();
        }
    }

    /**
     * Statistiques gamification globales
     */
    @GET
    @Path("stats")
    public Response getGlobalStats() {
        try {
            Long totalPoints = em.createQuery(
                "SELECT SUM(mp.totalPoints) FROM MemberPoints mp", Long.class)
                .getSingleResult();

            Long totalBadges = em.createQuery(
                "SELECT COUNT(mb) FROM MemberBadge mb", Long.class)
                .getSingleResult();

            Long activePlayers = em.createQuery(
                "SELECT COUNT(mp) FROM MemberPoints mp WHERE mp.currentStreakDays > 0", Long.class)
                .getSingleResult();

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalPointsAwarded", totalPoints != null ? totalPoints : 0);
            stats.put("totalBadgesUnlocked", totalBadges != null ? totalBadges : 0);
            stats.put("activePlayers", activePlayers != null ? activePlayers : 0);

            return Response.ok(stats).build();
        } catch (Exception e) {
            return Response.status(500).entity("Error: " + e.getMessage()).build();
        }
    }

    // DTOs
    public static class AddPointsRequest {
        public int points;
        public String reason;
    }
}

