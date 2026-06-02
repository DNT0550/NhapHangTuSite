package com.nhaphangtusite.subsystem.allocation.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import com.nhaphangtusite.model.AllocationPlan;
import com.nhaphangtusite.model.AllocationResult;
import com.nhaphangtusite.model.Site;
import com.nhaphangtusite.model.StockInfo;
import com.nhaphangtusite.subsystem.allocation.factory.DeliveryFactory;
import com.nhaphangtusite.subsystem.allocation.factory.DeliveryStrategy;

@Component
public class AllocationEngine {
	private static final Logger log = LoggerFactory.getLogger(AllocationEngine.class);
    public List<AllocationPlan> generateAllPlans(List<StockInfo> stocks, long daysAvailable, double requiredQty) {
        List<MatchedSiteOption> allOptions = findAllValidOptions(stocks, daysAvailable);
        if (allOptions.isEmpty()) return new ArrayList<>();
        
        Collections.sort(allOptions);

        List<List<AllocationResult>> validCombinations = new ArrayList<>();
        
        findCombinationsBacktracking(allOptions, 0, requiredQty, new ArrayList<>(), new HashSet<>(), validCombinations);

        validCombinations.sort((planA, planB) -> compareTwoPlans(planA, planB, allOptions));

        List<AllocationPlan> finalPlans = new ArrayList<>();
        int planCounter = 1;
        
        int limit = Math.min(validCombinations.size(), 5); 
        for (int i = 0; i < limit; i++) {
            String suffix = (i == 0) ? " (Tối ưu nhất)" : " (Dự phòng " + i + ")";
            finalPlans.add(new AllocationPlan("Phương án " + planCounter + suffix, validCombinations.get(i), requiredQty));
            planCounter++;
        }
        return finalPlans;
    }

    private void findCombinationsBacktracking(List<MatchedSiteOption> options, int index, double remainingQty,
                                              List<AllocationResult> currentCombo, Set<String> usedSites,
                                              List<List<AllocationResult>> resultList) {
        if (remainingQty <= 0) {
            resultList.add(new ArrayList<>(currentCombo));
            return;
        }
        if (index >= options.size()) return;

        MatchedSiteOption option = options.get(index);

        if (!usedSites.contains(option.getSiteCode())) {
            double takeQty = Math.min(remainingQty, option.getInStockQty());
            
            currentCombo.add(new AllocationResult(option.getSiteCode(), takeQty, option.getDeliveryMeans()));
            usedSites.add(option.getSiteCode());

            findCombinationsBacktracking(options, index + 1, remainingQty - takeQty, currentCombo, usedSites, resultList);

            currentCombo.remove(currentCombo.size() - 1);
            usedSites.remove(option.getSiteCode());
        }
        findCombinationsBacktracking(options, index + 1, remainingQty, currentCombo, usedSites, resultList);
    }

    private int compareTwoPlans(List<AllocationResult> planA, List<AllocationResult> planB, List<MatchedSiteOption> originalOptions) {
        if (planA.size() != planB.size()) {
            return Integer.compare(planA.size(), planB.size());
        }

        long shipCountA = planA.stream().filter(r -> "ship delivery".equalsIgnoreCase(r.getDeliveryMeans())).count();
        long shipCountB = planB.stream().filter(r -> "ship delivery".equalsIgnoreCase(r.getDeliveryMeans())).count();
        if (shipCountA != shipCountB) {
            return Long.compare(shipCountB, shipCountA);
        }

        double maxStockA = getMaxOriginalStock(planA, originalOptions);
        double maxStockB = getMaxOriginalStock(planB, originalOptions);
        return Double.compare(maxStockB, maxStockA);
    }

    private double getMaxOriginalStock(List<AllocationResult> plan, List<MatchedSiteOption> originalOptions) {
        return plan.stream()
                .mapToDouble(res -> originalOptions.stream()
                        .filter(opt -> opt.getSiteCode().equals(res.getSiteCode()))
                        .mapToDouble(MatchedSiteOption::getInStockQty).findFirst().orElse(0))
                .max().orElse(0);
    }

    private List<MatchedSiteOption> findAllValidOptions(List<StockInfo> stocks, long daysAvailable) {
        List<MatchedSiteOption> options = new ArrayList<>();
        
        String[] transportTypes = {"SHIP", "AIR"}; 

        for (StockInfo stock : stocks) {
            if (stock.getInStockQuantity() <= 0) continue;
            Site site = stock.getSite();
            if (site == null) continue;

            for (String type : transportTypes) {
                try {
                    DeliveryStrategy strategy = DeliveryFactory.getDeliveryMethod(type);
                    if (strategy.getDurationDays(site) <= daysAvailable) {
                        options.add(new MatchedSiteOption(
                                site.getSiteCode(),
                                stock.getInStockQuantity(),
                                strategy.getMeansName(),
                                strategy.getPriorityValue()
                        ));
                    }
                } catch (IllegalArgumentException ex) {
                    log.warn("Phương thức vận chuyển không hợp lệ cấu hình: {}", type, ex);
                }
            }
        }
        return options;
    }
}
