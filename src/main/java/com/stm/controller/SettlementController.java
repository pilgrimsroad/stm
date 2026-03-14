package com.stm.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;
import com.stm.dto.AdjustmentCommand;
import com.stm.dto.SettlementSearchRequest;
import com.stm.model.SettlementType;
import com.stm.service.SettlementService;


@Controller
@RequestMapping("/accounts/settlement")
public class SettlementController {

    private final SettlementService settlementService;

    public SettlementController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @GetMapping("/stats")
    public ModelAndView searchStats(
            @RequestParam String yymm,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam String type
    ) throws Exception {
        SettlementSearchRequest request = new SettlementSearchRequest();
        request.setYymm(yymm);
        request.setFromDate(fromDate);
        request.setToDate(toDate);
        request.setType(SettlementType.valueOf(type));

        List<Map<String, Object>> data = settlementService.searchSettlementStats(request);
        int settlementStatus = settlementService.getSettlementStatus(yymm, SettlementType.valueOf(type));

        ModelAndView mav = new ModelAndView("accounts/settlement/stats");
        mav.addObject("typeFlag", settlementStatus > 0 ? "CLOSE" : "REALTIME");
        mav.addObject("costSettlementStats", data);
        mav.addObject("yymm", yymm);
        mav.addObject("type", type);
        return mav;
    }

    @GetMapping("/stats/realtime")
    public ModelAndView searchRealtimeStats(
            @RequestParam String yymm,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate
    ) throws Exception {
        SettlementSearchRequest request = new SettlementSearchRequest();
        request.setYymm(yymm);
        request.setFromDate(fromDate);
        request.setToDate(toDate);
        request.setType(SettlementType.CUSTOMER);

        List<Map<String, Object>> data = settlementService.getRealtimeSettlementStats(request);
        ModelAndView mav = new ModelAndView("accounts/settlement/stats");
        mav.addObject("typeFlag", "REALTIME");
        mav.addObject("costSettlementStats", data);
        mav.addObject("yymm", yymm);
        mav.addObject("type", SettlementType.CUSTOMER.name());
        return mav;
    }

    @GetMapping("/stats/closed")
    public ModelAndView searchClosedStats(
            @RequestParam String yymm,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate
    ) throws Exception {
        SettlementSearchRequest request = new SettlementSearchRequest();
        request.setYymm(yymm);
        request.setFromDate(fromDate);
        request.setToDate(toDate);
        request.setType(SettlementType.CUSTOMER);

        List<Map<String, Object>> data = settlementService.getClosedSettlementStats(request);
        ModelAndView mav = new ModelAndView("accounts/settlement/stats");
        mav.addObject("typeFlag", "CLOSE");
        mav.addObject("costSettlementStats", data);
        mav.addObject("yymm", yymm);
        mav.addObject("type", SettlementType.CUSTOMER.name());
        return mav;
    }

    @PostMapping("/close")
    public ModelAndView closeSettlement(
            @RequestParam String yymm,
            @RequestParam String fromDate,
            @RequestParam String toDate,
            @RequestParam String type,
            @RequestParam String operatorId
    ) throws Exception {
        SettlementSearchRequest request = new SettlementSearchRequest();
        request.setYymm(yymm);
        request.setFromDate(fromDate);
        request.setToDate(toDate);
        request.setType(SettlementType.valueOf(type));
        settlementService.closeSettlement(request, operatorId);

        ModelAndView mav = new ModelAndView("common/message");
        mav.addObject("message", "정산이 완료되었습니다.");
        mav.addObject("returnURL", "/accounts/settlement/stats.do");
        return mav;
    }

    @PostMapping("/cancel")
    public ModelAndView cancelSettlement(
            @RequestParam String yymm,
            @RequestParam String type,
            @RequestParam String operatorId
    ) throws Exception {
        settlementService.cancelSettlement(yymm, SettlementType.valueOf(type), operatorId);

        ModelAndView mav = new ModelAndView("common/message");
        mav.addObject("message", "정산 마감이 취소되었습니다.");
        mav.addObject("returnURL", "/accounts/settlement/stats.do");
        return mav;
    }

    @PostMapping("/close-toggle")
    @ResponseBody
    public Map<String, Object> closeOrCancelSettlement(
            @RequestParam String yymm,
            @RequestParam String fromDate,
            @RequestParam String toDate,
            @RequestParam String type,
            @RequestParam String operatorId
    ) throws Exception {
        SettlementSearchRequest request = new SettlementSearchRequest();
        request.setYymm(yymm);
        request.setFromDate(fromDate);
        request.setToDate(toDate);
        request.setType(SettlementType.valueOf(type));

        boolean closed = settlementService.closeOrCancelSettlement(request, operatorId);
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("action", closed ? "closed" : "cancelled");
        return response;
    }

    @PostMapping("/adjustment")
    @ResponseBody
    public Map<String, Object> createAdjustment(
            @RequestParam String yymm,
            @RequestParam String type,
            @RequestParam String customerId,
            @RequestParam int qty,
            @RequestParam int amount,
            @RequestParam int delivery,
            @RequestParam String operatorId
    ) throws Exception {
        AdjustmentCommand command = new AdjustmentCommand();
        command.setYymm(yymm);
        command.setType(SettlementType.valueOf(type));
        command.setCustomerId(customerId);
        command.setAdjustQty(qty);
        command.setAdjustAmount(amount);
        command.setAdjustDelivery(delivery);
        command.setOperatorId(operatorId);
        settlementService.createAdjustment(command);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("retUrl", "/accounts/settlement/srchStats.do");
        return response;
    }

    @GetMapping("/status")
    @ResponseBody
    public Map<String, Object> getSettlementStatus(
            @RequestParam String yymm,
            @RequestParam String type
    ) throws Exception {
        int setStatus = settlementService.getSettlementStatus(yymm, SettlementType.valueOf(type));
        Map<String, Object> response = new HashMap<>();
        response.put("setStatus", setStatus > 0 ? 1 : 0);
        return response;
    }
}
