package org.example.gym_app.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.example.gym_app.service.DashboardService;
import org.example.gym_app.util.CdiUtils;

import java.util.Map;

@Path("/admin/dashboard")
@Produces(MediaType.APPLICATION_JSON)
public class DashboardResource {

    private DashboardService getDashboardService() {
        return CdiUtils.getBean(DashboardService.class);
    }

    @GET
    @Path("/revenue")
    public Map<String, Double> revenueThisYear() {
        return getDashboardService().revenueByMonth(java.time.LocalDate.now().getYear());
    }

    @GET
    @Path("/members-status")
    public Map<String, Long> membersStatus() {
        return getDashboardService().membersStatusCounts();
    }

    @GET
    @Path("/attendance-rate")
    public double attendanceRate() {
        return getDashboardService().attendanceRate();
    }

    @GET
    @Path("/peak-hours")
    public Map<Integer, Long> peakHours() {
        return getDashboardService().peakHoursTop(5);
    }

    @GET
    @Path("/top-plans")
    public Map<String, Long> topPlans() {
        return getDashboardService().topPlansSold(5);
    }
}
