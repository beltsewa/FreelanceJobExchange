package freelance_job_exchange.tasks_and_responses_management.controller;

import freelance_job_exchange.tasks_and_responses_management.DTO.AppealFirstRequestDTO;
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
import io.swagger.v3.oas.annotations.Operation;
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

    @Operation(summary = "Создание обращения", description = "Требуется авторизация подтверждённым аккаунтом с ролью CUSTOMER или CONTRACTOR.")
    @PostMapping("/addAppeal")
    public ResponseEntity<?> addNewAppeal(@RequestHeader("Authorization") String authHeader, @RequestBody AppealFirstRequestDTO appealRequest)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotCustomerOrContractorForbiddenException(author);
        AppealRequest ar = new AppealRequest(author.getId(), appealRequest.getTheme(), appealRequest.getDescription());
        Appeal appealToSave = appealService.appealRequestToAppeal(ar);
        appealService.saveAppeal(appealToSave);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(summary = "Получение всех текущих обращений", description = "Требуется авторизация аккаунтом с ролью ADMIN.")
    @GetMapping("/getAllActualAppeals")
    public List<AppealResponse> getAllAppeals(@RequestHeader("Authorization") String authHeader)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotAdminForbiddenException(author);
        List<AppealResponse> responses = appealService.appealsToAppealsResponses(appealService.getAllActualAppeals());
        return responses;
    }

    @Operation(summary = "Закрытие обращения без ответа на него", description = "Требуется авторизация аккаунтом с ролью ADMIN. Параметр - id обращения")
    @PostMapping("/closeAppeal")
    public ResponseEntity<?> closeAppeal(@RequestHeader("Authorization") String authHeader, @RequestParam UUID appealId)
            throws NotFoundAppealException,
            EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotAdminForbiddenException(author);
        appealService.closeAppeal(appealId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(summary = "Поулчение всех актуальных обращений пользователя", description = "Требуется авторизация подтверждённым аккаунтом с ролью CUSTOMER или CONTRACTOR")
    @GetMapping("/getMyActualAppeals")
    public List<AppealResponse> getAllActualMyAppeals(@RequestHeader("Authorization") String authHeader)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotCustomerOrContractorForbiddenException(author);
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

    @ExceptionHandler(EmptyServerResponseException.class)
    private ResponseEntity<?> handleEmptyServerResponseException(EmptyServerResponseException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(ErrorResponseException.class)
    private ResponseEntity<?> handleErrorResponseException(ErrorResponseException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IOException.class)
    private ResponseEntity<?> handleIOException(IOException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ForbiddenActionException.class)
    private ResponseEntity<?> handleForbiddenActionException(ForbiddenActionException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.FORBIDDEN);
    }

}
