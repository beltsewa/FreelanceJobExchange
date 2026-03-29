package freelance_job_exchange.tasks_and_responses_management.controller;

import freelance_job_exchange.tasks_and_responses_management.DTO.AppealRequest;
import freelance_job_exchange.tasks_and_responses_management.DTO.AppealResponse;
import freelance_job_exchange.tasks_and_responses_management.MyEmailSender;
import freelance_job_exchange.tasks_and_responses_management.entity.Appeal;
import freelance_job_exchange.tasks_and_responses_management.exceptions.EmptyServerResponseException;
import freelance_job_exchange.tasks_and_responses_management.exceptions.ErrorResponseException;
import freelance_job_exchange.tasks_and_responses_management.exceptions.ForbiddenActionException;
import freelance_job_exchange.tasks_and_responses_management.exceptions.NotFoundAppealException;
import freelance_job_exchange.tasks_and_responses_management.service.AppealService;
import freelance_job_exchange.tasks_and_responses_management.userManagement.User;
import freelance_job_exchange.tasks_and_responses_management.userManagement.UserInfoUtil;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@AllArgsConstructor
@RequestMapping("/appeals")
public class AppealController
{
    private final AppealService appealService;
    private final UserInfoUtil userInfo = new UserInfoUtil();
    private final MyEmailSender emailSender = new MyEmailSender();

    @PostMapping("/addAppeal")
    public ResponseEntity<?> addNewAppeal(@RequestHeader("Authorization") String authHeader, AppealRequest appealRequest)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserContractor(author))
            throw new ForbiddenActionException();
        appealRequest.setAuthor(author.getId());
        Appeal appealToSave = appealService.appealRequestToAppeal(appealRequest);
        appealService.saveAppeal(appealToSave);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/getAllActualAppeals")
    public List<AppealResponse> getAllAppeals(@RequestHeader("Authorization") String authHeader)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserAdmin(author))
            throw new ForbiddenActionException();
        List<AppealResponse> responses = appealService.appealsToAppealsResponses(appealService.getAllActualAppeals());
        return responses;
    }

    @PostMapping("/closeAppeal")
    public ResponseEntity<?> closeAppeal(@RequestHeader("Authorization") String authHeader, UUID appealId)
            throws NotFoundAppealException,
            EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserAdmin(author))
            throw new ForbiddenActionException();
        appealService.closeAppeal(appealId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/getMyActualAppeals")
    public List<AppealResponse> getAllActualMyAppeals(@RequestHeader("Authorization") String authHeader)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserCustomer(author) && !userInfo.isUserContractor(author))
            throw new ForbiddenActionException();
        List<Appeal> appeals = appealService.getAllActualAppealsByUser(author.getId());
        List<AppealResponse> responses = appealService.appealsToAppealsResponses(appeals);
        return responses;
    }

    //************************************************ EXCEPTIONS HANDLERS ************************************************//
    @ExceptionHandler(NotFoundAppealException.class)
    private ResponseEntity<?> handleNotFoundAppealException(NotFoundAppealException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    private ResponseEntity<?> handleException(Exception ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

}
