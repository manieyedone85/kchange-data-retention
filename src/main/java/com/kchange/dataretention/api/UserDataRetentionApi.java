package com.kchange.dataretention.api;

import com.kchange.dataretention.model.UserDeidentifiedData;
import com.kchange.dataretention.model.UserRetentionData;
import com.kchange.dataretention.service.DataRetentionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Created by mani on 31/03/2021.
 */
@RestController
@Slf4j
public class UserDataRetentionApi {
    @Autowired
    DataRetentionService dataRetentionService;

    /**
     * Method to get all created Notification from the db.
     *
     * @return
     */
    @GetMapping("/")
    public ResponseEntity<List<UserRetentionData>> getAllNotification(@RequestParam(value = "userInfo") String userInfo,
                                                                      @RequestParam(value = "startDate") LocalDateTime startDate,
                                                                      @RequestParam(value = "endDate") LocalDateTime endDate) throws Exception {
        log.info("Get All DataForInvestigation");
        return ResponseEntity.ok(dataRetentionService.getDataForInvestigation(userInfo, startDate, endDate));
    }

    /**
     * Method to get all created Notification from the db.
     *
     * @return
     */
    @GetMapping("/DataForInvestigation")
    public ResponseEntity<UserDeidentifiedData> getDeidentifiedData(@RequestParam(value = "id") String id) throws Exception {
        log.info("Get All DataForInvestigation");
        return ResponseEntity.ok(dataRetentionService.getDeidentifiedData(id));
    }

}
