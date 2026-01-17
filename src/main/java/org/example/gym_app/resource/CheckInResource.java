package org.example.gym_app.resource;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.example.gym_app.model.CheckIn;
import org.example.gym_app.model.Member;
import org.example.gym_app.service.GamificationService;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Resource pour gestion des check-ins / présences
 */
@Path("/checkins")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CheckInResource {

    @Inject
    private EntityManager em;

    @Inject
    private GamificationService gamificationService;

    /**
     * Enregistrer un check-in
     */
    @POST
    @Transactional
    public Response checkIn(CheckInRequest request, @Context SecurityContext securityContext) {
        try {
            // Récupérer le membre (via username du token ou memberId fourni)
            Member member;
            if (request.memberId != null) {
                member = em.find(Member.class, request.memberId);
            } else {
                // Récupérer depuis token JWT
                String username = securityContext.getUserPrincipal().getName();
                List<Member> members = em.createQuery(
                    "SELECT m FROM Member m WHERE m.userAccount.username = :username", Member.class)
                    .setParameter("username", username)
                    .getResultList();

                if (members.isEmpty()) {
                    return Response.status(404).entity("Member not found").build();
                }
                member = members.get(0);
            }

            if (member == null) {
                return Response.status(404).entity("Member not found").build();
            }

            // Créer le check-in
            CheckIn checkIn = new CheckIn();
            checkIn.setMember(member);
            checkIn.setCheckinTime(LocalDateTime.now());
            checkIn.setLocation(request.location);
            checkIn.setNotes(request.notes);
            em.persist(checkIn);

            // Gamification : points + streak
            gamificationService.recordCheckin(member);
            gamificationService.checkAndAwardBadges(member);

            return Response.status(201).entity(checkIn).build();
        } catch (Exception e) {
            return Response.status(500).entity("Error: " + e.getMessage()).build();
        }
    }

    /**
     * Enregistrer un checkout
     */
    @POST
    @Path("{id}/checkout")
    @Transactional
    public Response checkOut(@PathParam("id") Long id, CheckoutRequest request) {
        try {
            CheckIn checkIn = em.find(CheckIn.class, id);
            if (checkIn == null) {
                return Response.status(404).build();
            }

            checkIn.setCheckoutTime(LocalDateTime.now());
            if (request.caloriesBurned != null) {
                checkIn.setCaloriesBurned(request.caloriesBurned);
            }
            em.merge(checkIn);

            return Response.ok(checkIn).build();
        } catch (Exception e) {
            return Response.status(500).entity("Error: " + e.getMessage()).build();
        }
    }

    /**
     * Liste des check-ins d'un membre
     */
    @GET
    @Path("member/{memberId}")
    public Response getMemberCheckins(@PathParam("memberId") Long memberId,
                                       @QueryParam("limit") @DefaultValue("30") int limit) {
        List<CheckIn> checkins = em.createQuery(
            "SELECT c FROM CheckIn c WHERE c.member.id = :memberId ORDER BY c.checkinTime DESC",
            CheckIn.class)
            .setParameter("memberId", memberId)
            .setMaxResults(limit)
            .getResultList();

        return Response.ok(checkins).build();
    }

    /**
     * Statistiques check-ins
     */
    @GET
    @Path("stats/today")
    public Response getTodayStats() {
        LocalDateTime todayStart = LocalDateTime.now().toLocalDate().atStartOfDay();

        Long count = em.createQuery(
            "SELECT COUNT(c) FROM CheckIn c WHERE c.checkinTime >= :start", Long.class)
            .setParameter("start", todayStart)
            .getSingleResult();

        return Response.ok("{\"membersToday\": " + count + "}").build();
    }

    // DTOs
    public static class CheckInRequest {
        public Long memberId; // Optionnel si JWT
        public String location;
        public String notes;
    }

    public static class CheckoutRequest {
        public Integer caloriesBurned;
    }
}

