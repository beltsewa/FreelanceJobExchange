package freelance_job_exchange.tasks_and_responses_management.controller;

import freelance_job_exchange.tasks_and_responses_management.DTO.ResponseAppealDTO;
import freelance_job_exchange.tasks_and_responses_management.DTO.ResponseDTO;
import freelance_job_exchange.tasks_and_responses_management.DTO.ResponseTaskDTO;
import freelance_job_exchange.tasks_and_responses_management.MyEmailSender;
import freelance_job_exchange.tasks_and_responses_management.entity.Response;
import freelance_job_exchange.tasks_and_responses_management.entity.Task;
import freelance_job_exchange.tasks_and_responses_management.exceptions.*;
import freelance_job_exchange.tasks_and_responses_management.service.ResponseService;
import freelance_job_exchange.tasks_and_responses_management.service.TaskService;
import freelance_job_exchange.tasks_and_responses_management.userManagement.User;
import freelance_job_exchange.tasks_and_responses_management.userManagement.UserInfoUtil;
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

    @PostMapping("/addResponseToTask")
    public ResponseEntity<?> addResponseToTask(@RequestHeader("Authorization") String authHeader, ResponseDTO responseDTO)
            throws NotFoundTaskException,
            NotFoundAppealException,
            InvalidResponseException,
            ForbiddenActionException,
            CanNotCreateTaskResponseException,
            EmptyServerResponseException,
            ErrorResponseException,
            IOException
    {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserContractor(author))
            throw new ForbiddenActionException();
        Response response = responseService.responseDTOToResponseWhenPublishing(responseDTO);

        response.setAuthorId(author.getId());
        responseService.addResponseToTask(response);
        String email = userInfo.getUserEmail(response.getTask().getCustomerId());
        ResponseTaskDTO responseTaskDTO = responseService.responseToResponseTaskDTO(response);
        String loginContractor = userInfo.getUserLogin(response.getAuthorId());
        emailSender.sendMessageAboutNewResponseToTask(email, responseTaskDTO, loginContractor);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/addResponseToAppeal")
    public ResponseEntity<?> addResponseToAppeal(@RequestHeader("Authorization") String authHeader, ResponseDTO responseDTO)
            throws NotFoundTaskException,
            NotFoundAppealException,
            InvalidResponseException,
            EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException,
            CanNotCreateAppealResponseException
    {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserAdmin(author))
            throw new ForbiddenActionException();
        Response response = responseService.responseDTOToResponseWhenPublishing(responseDTO);

        response.setAuthorId(author.getId());
        responseService.addResponseToAppeal(response);
        String email = userInfo.getUserEmail(response.getTask().getCustomerId());
        ResponseAppealDTO responseAppealDTO = responseService.responseToResponseAppealDTO(response);
        emailSender.sendMessageAboutNewResponseToAppeal(email, responseAppealDTO);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/getAllContractorsTasksResponses")
    public ResponseEntity<?> getAllContractorsTasksResponses(@RequestHeader("Authorization") String authHeader)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserContractor(author))
            throw new ForbiddenActionException();
        List<ResponseTaskDTO> res = new ArrayList<>();
        for(Response response : responseService.getAllContractorsTasksResponses(author.getId()))
        {
            res.add(responseService.responseToResponseTaskDTO(response));
        }
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @GetMapping("/getAllUsersAppealsResponses")
    public ResponseEntity<?> getAllUsersAppealsResponses(@RequestHeader("Authorization") String authHeader)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserCustomer(author) && !userInfo.isUserContractor(author))
            throw new ForbiddenActionException();
        List<ResponseTaskDTO> res = new ArrayList<>();
        for(Response response : responseService.getAllUsersAppealsResponses(author.getId()))
        {
            res.add(responseService.responseToResponseTaskDTO(response));
        }
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @GetMapping("/getAllResponsesToAllCustomersTasks")
    public ResponseEntity<?> getAllResponsesToAllCustomersTasks(@RequestHeader("Authorization") String authHeader)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserCustomer(author))
            throw new ForbiddenActionException();
        List<ResponseTaskDTO> res = new ArrayList<>();
        for(Response response : responseService.getAllResponsesToAllCustomersTasks(author.getId()))
        {
            res.add(responseService.responseToResponseTaskDTO(response));
        }
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @GetMapping("/getAllResponsesToTask")
    public ResponseEntity<?> getAllResponsesToTask(@RequestHeader("Authorization") String authHeader, UUID taskId)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            NotFoundTaskException,
            ForbiddenActionException
    {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserCustomer(author))
            throw new ForbiddenActionException();
        Task task = taskService.getTaskById(taskId);
        if(task.getCustomerId().equals(author.getId()))
            throw new ForbiddenActionException();

        List<ResponseTaskDTO> res = new ArrayList<>();
        for(Response response : responseService.getAllResponsesToTask(task))
        {
            res.add(responseService.responseToResponseTaskDTO(response));
        }
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @PutMapping("/closeTaskResponse")
    public ResponseEntity<?> closeTaskResponse(@RequestHeader("Authorization") String authHeader, UUID responseId)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException,
            NotFoundResponseException,
            CanNotCloseResponseException
    {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserCustomer(author))
            throw new ForbiddenActionException();
        responseService.closeTaskResponse(responseId, author.getId());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/closeAppealResponse")
    public ResponseEntity<?> closeAppealResponse(@RequestHeader("Authorization") String authHeader, UUID responseId)
            throws NotFoundResponseException,
            CanNotCloseResponseException,
            NotFoundAppealException,
            EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserAdmin(author))
            throw new ForbiddenActionException();
        responseService.closeAppealResponse(responseId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/cancelResponse")
    public ResponseEntity<?> cancelResponse(@RequestHeader("Authorization") String authHeader, UUID responseId)
            throws NotFoundResponseException,
            EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserContractor(author))
            throw new ForbiddenActionException();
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

}
