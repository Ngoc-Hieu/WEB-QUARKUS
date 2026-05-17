package quarkus.haui.controller;

import java.time.LocalDate;
import java.util.List;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import quarkus.haui.dto.AccountStatsDto;
import quarkus.haui.dto.ProductStatsDto;
import quarkus.haui.service.AdminStatsService;
import java.util.stream.IntStream;

@RolesAllowed("admin")
@Path("/admin")
public class AdminController extends BaseController {

        @Inject
        AdminStatsService adminStatsService;

        @Inject
        @Location("admin/stats.html")
        Template statsTemplate;

        @GET
        @Path("/stats")
        @Produces(MediaType.TEXT_HTML)
        public Response statsPage(@QueryParam("year") Integer year,
                        @QueryParam("month") Integer month) {

                LocalDate today = LocalDate.now();
                int currentYear = (year != null && year > 2000) ? year : today.getYear();
                int currentMonth = (month != null && month >= 1 && month <= 12) ? month : today.getMonthValue();

                // Thống kê sản phẩm tháng hiện tại
                List<ProductStatsDto> productStats = adminStatsService.getProductStatsByMonth(currentYear,
                                currentMonth);
                double totalRevenueAll = productStats.stream()
                                .mapToDouble(ProductStatsDto::getTotalRevenue)
                                .sum();

                for (ProductStatsDto p : productStats) {
                        int percent = totalRevenueAll == 0
                                        ? 0
                                        : (int) ((p.getTotalRevenue() / totalRevenueAll) * 100);

                        p.setPercent(percent);
                }
                List<ProductStatsDto> topProductStats = productStats.subList(0, Math.min(productStats.size(), 5));

                // Thống kê tài khoản tháng hiện tại
                List<AccountStatsDto> accountStats = adminStatsService.getAccountStatsByMonth(currentYear,
                                currentMonth);

                // Doanh thu tháng
                double monthlyRevenue = adminStatsService.getMonthlyRevenue(currentYear, currentMonth);

                // Doanh thu 12 tháng trong năm
                List<Double> yearlyRevenue = adminStatsService.getYearlyRevenueByMonth(currentYear);
                String yearlyRevenueJson = yearlyRevenue.toString();

                // Đếm giao dịch tháng
                long totalInvoices = adminStatsService.countInvoicesByMonth(currentYear, currentMonth);
                long totalSales = adminStatsService.countSalesByMonth(currentYear, currentMonth);

                TemplateInstance page = statsTemplate
                                .data("security", security())
                                .data("today", today)
                                .data("currentYear", currentYear)
                                .data("currentMonth", currentMonth)
                                .data("productStats", productStats)
                                .data("accountStats", accountStats)
                                .data("monthlyRevenue", monthlyRevenue)
                                .data("yearlyRevenue", yearlyRevenue)
                                .data("totalInvoices", totalInvoices)
                                .data("topProductStats", topProductStats)
                                .data("yearlyRevenueJson", yearlyRevenueJson)
                                .data("months", IntStream.rangeClosed(1, 12).boxed().toList())
                                .data("years", IntStream.rangeClosed(2023, 2027).boxed().toList())
                                .data("totalSales", totalSales);

                return Response.ok(page).build();
        }
}
