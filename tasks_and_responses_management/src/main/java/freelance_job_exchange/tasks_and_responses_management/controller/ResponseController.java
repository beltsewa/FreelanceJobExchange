package freelance_job_exchange.tasks_and_responses_management.controller;

import freelance_job_exchange.tasks_and_responses_management.DTO.*;
import freelance_job_exchange.tasks_and_responses_management.ErrorsStatusesEnum;
import freelance_job_exchange.tasks_and_responses_management.MyEmailSender;
import freelance_job_exchange.tasks_and_responses_management.entity.Response;
import freelance_job_exchange.tasks_and_responses_management.entity.Task;
import freelance_job_exchange.tasks_and_responses_management.exceptions.*;
import freelance_job_exchange.tasks_and_responses_management.service.ResponseService;
import freelance_job_exchange.tasks_and_responses_management.service.TaskService;
import freelance_job_exchange.tasks_and_responses_management.userManagement.User;
import freelance_job_exchange.tasks_and_responses_management.userManagement.UserInfoUtil;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@AllArgsConstructor
@RequestMapping("/responses")
public class ResponseController
{
    private final ResponseService responseService;
    private final TaskService taskService;
    private final UserInfoUtil userInfo = new UserInfoUtil();
    private final MyEmailSender emailSender = new MyEmailSender();

    @Operation(summary = "Создание отклика на задачу", description = "Требуется авторизация подтверждённым аккаунтом с ролью CONTRACTOR")
    @PostMapping("/addResponseToTask")
    public ResponseEntity<?> addResponseToTask(@RequestHeader("Authorization") String authHeader, @RequestBody TaskResponseRequest taskResponseRequest)
            throws NotFoundTaskException,
            NotFoundAppealException,
            InvalidResponseException,
            ForbiddenActionException,
            CanNotCreateTaskResponseException,
            EmptyServerResponseException,
            ErrorResponseException,
            IOException, EmailSendErrorException {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotContractorForbiddenException(author);
        ResponseDTO responseDTO = new ResponseDTO(null, taskResponseRequest.getTaskId(), author.getId(), taskResponseRequest.getComment());
        Response response = responseService.responseDTOToResponseWhenPublishing(responseDTO);
        response.setAuthorId(author.getId());
        responseService.addResponseToTask(response);
        String email = userInfo.getUserEmail(response.getTask().getCustomerId(), authHeader);
        ResponseTaskDTO responseTaskDTO = responseService.responseToResponseTaskDTO(response);
        emailSender.sendMessageAboutNewResponseToTask(email, responseTaskDTO, author.getLogin());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(summary = "Создание ответа на обращение", description = "Требуется авторизация аккаунтом с ролью ADMIN. В теле запроса автора не указывать")
    @PostMapping("/addResponseToAppeal")
    public ResponseEntity<?> addResponseToAppeal(@RequestHeader("Authorization") String authHeader, @RequestBody AppealResponseRequest appealResponseRequest)
            throws NotFoundTaskException,
            NotFoundAppealException,
            InvalidResponseException,
            EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException,
            CanNotCreateAppealResponseException, EmailSendErrorException
    {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotAdminForbiddenException(author);
        ResponseDTO responseDTO = new ResponseDTO(appealResponseRequest.getAppealId(), null, author.getId(), appealResponseRequest.getComment());
        Response response = responseService.responseDTOToResponseWhenPublishing(responseDTO);

        response.setAuthorId(author.getId());
        responseService.addResponseToAppeal(response);
        ResponseAppealDTO responseAppealDTO = responseService.responseToResponseAppealDTO(response);
        String email = userInfo.getUserEmail(response.getAppeal().getAuthor(), authHeader);
        emailSender.sendMessageAboutNewResponseToAppeal(email, responseAppealDTO);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(summary = "Получение всех откликов на задачи, сделанных исполнителем", description = "Требуется авторизация подтверждённым аккаунтом с ролью CONTRACTOR")
    @GetMapping("/getAllContractorsTasksResponses")
    public ResponseEntity<?> getAllContractorsTasksResponses(@RequestHeader("Authorization") String authHeader)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotContractorForbiddenException(author);
        List<ResponseTaskDTO> res = new ArrayList<>();
        for(Response response : responseService.getAllContractorsTasksResponses(author.getId()))
        {
            res.add(responseService.responseToResponseTaskDTO(response));
        }
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @Operation(summary = "Получение всех ответов на обращения, сделанные пользователем", description = "Требуется авторизация подтверждённым аккаунтом с ролью CONTRACTOR")
    @GetMapping("/getAllUsersAppealsResponses")
    public ResponseEntity<?> getAllUsersAppealsResponses(@RequestHeader("Authorization") String authHeader)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotCustomerOrContractorForbiddenException(author);
        List<ResponseAppealDTO> res = new ArrayList<>();
        for(Response response : responseService.getAllUsersAppealsResponses(author.getId()))
        {
            res.add(responseService.responseToResponseAppealDTO(response));
        }
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @Operation(summary = "Получение всех откликов на все задачи, размещённые заказчиком", description = "Требуется авторизация подтверждённым аккаунтом с ролью CUSTOMER")
    @GetMapping("/getAllResponsesToAllCustomersTasks")
    public ResponseEntity<?> getAllResponsesToAllCustomersTasks(@RequestHeader("Authorization") String authHeader)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotCustomerForbiddenException(author);
        List<ResponseTaskDTO> res = new ArrayList<>();
        for(Response response : responseService.getAllResponsesToAllCustomersTasks(author.getId()))
        {
            res.add(responseService.responseToResponseTaskDTO(response));
        }
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @Operation(summary = "Получение всех откликов на задачу, размещённую заказчиком", description = "Требуется авторизация подтверждённым аккаунтом с ролью CUSTOMER. Параметр - id задачи")
    @GetMapping("/getAllResponsesToTask")
    public ResponseEntity<?> getAllResponsesToTask(@RequestHeader("Authorization") String authHeader, @RequestParam UUID taskId)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            NotFoundTaskException,
            ForbiddenActionException
    {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotCustomerForbiddenException(author);
        Task task = taskService.getTaskById(taskId);
        if(!task.getCustomerId().equals(author.getId()))
            throw new ForbiddenActionException();

        List<ResponseTaskDTO> res = new ArrayList<>();
        for(Response response : responseService.getAllResponsesToTask(task, author.getId()))
        {
            res.add(responseService.responseToResponseTaskDTO(response));
        }
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @Operation(summary = "Отметить отклик на задачу как выполненный", description = "Требуется авторизация подтверждённым аккаунтом с ролью CUSTOMER. Параметр - id отклика")
    @PutMapping("/markTaskResponseAsDone")
    public ResponseEntity<?> markTaskResponseAsDone(@RequestHeader("Authorization") String authHeader, @RequestParam UUID responseId)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException,
            NotFoundResponseException,
            CanNotCloseResponseException, EmailSendErrorException {
        User author = userInfo.authentificateUser(authHeader);
        Response response = responseService.getResponseById(responseId);
        userInfo.ifNotCustomerForbiddenException(author);
        responseService.closeTaskResponse(responseId, author.getId());
        String contractorEmail = userInfo.getUserEmail(response.getAuthorId(), authHeader);
        emailSender.sendMessageAboutMarkingTaskResponseAsDone(contractorEmail, response.getTask().getName(), author.getLogin());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(summary = "Отклонить отклик на задачу", description = "Требуется авторизация подтверждённым аккаунтом с ролью CUSTOMER. Параметр - id отклика")
    @PutMapping("/closeTaskResponseAsDone")
    public ResponseEntity<?> closeTaskResponse(@RequestHeader("Authorization") String authHeader, @RequestParam UUID responseId)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException,
            NotFoundResponseException,
            CanNotCloseResponseException, EmailSendErrorException {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotCustomerForbiddenException(author);
        responseService.canselTaskResponse(responseId, author.getId());
        Response response = responseService.getResponseById(responseId);
        String contractorEmail = userInfo.getUserEmail(response.getAuthorId(), authHeader);
        emailSender.sendMessageAboutMarkingTaskResponseAsCancel(contractorEmail, response.getTask().getName(), author.getLogin());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(summary = "Пометить ответ на обращение как завершённый", description = "Требуется авторизация подтверждённым аккаунтом с ролью ADMIN. Параметр - id ответа. Так же закрытым помечается обращение")
    @PutMapping("/closeAppealResponse")
    public ResponseEntity<?> closeAppealResponse(@RequestHeader("Authorization") String authHeader, @RequestParam UUID responseId)
            throws NotFoundResponseException,
            CanNotCloseResponseException,
            NotFoundAppealException,
            EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotAdminForbiddenException(author);
        responseService.closeAppealResponse(responseId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(summary = "Отмена отклика", description = "Требуется авторизация подтверждённым аккаунтом с ролью CONTRACTOR. Параметр - id отклика")
    @PutMapping("/cancelResponse")
    public ResponseEntity<?> cancelResponse(@RequestHeader("Authorization") String authHeader, @RequestParam UUID responseId)
            throws NotFoundResponseException,
            EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotContractorForbiddenException(author);
        responseService.cancelResponse(responseId, author.getId());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    //************************************************ EXCEPTIONS HANDLERS ************************************************//
    @ExceptionHandler(NotFoundAppealException.class)
    private ResponseEntity<?> handleNotFoundAppealException(NotFoundAppealException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(InvalidResponseException.class)
    private ResponseEntity<?> handleInvalidResponseException(InvalidResponseException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NotFoundTaskException.class)
    private ResponseEntity<?> handleNotFoundTaskException(NotFoundTaskException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(EmptyServerResponseException.class)
    private ResponseEntity<?> handleEmptyServerResponseException(EmptyServerResponseException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ErrorResponseException.class)
    private ResponseEntity<?> handleErrorResponseException(ErrorResponseException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ForbiddenActionException.class)
    private ResponseEntity<?> handleForbiddenActionException(ForbiddenActionException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.FORBIDDEN);
    }
    @ExceptionHandler(CanNotCreateTaskResponseException.class)
    private ResponseEntity<?> handleCanNotCreateTaskResponseException(CanNotCreateTaskResponseException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(EmailSendErrorException.class)
    private ResponseEntity<?> handleEmailSendErrorException(EmailSendErrorException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
    }

}
