package freelance_job_exchange.tasks_and_responses_management.controller;

import freelance_job_exchange.tasks_and_responses_management.DTO.TaskRequest;
import freelance_job_exchange.tasks_and_responses_management.DTO.TaskResponse;
import freelance_job_exchange.tasks_and_responses_management.MyEmailSender;
import freelance_job_exchange.tasks_and_responses_management.entity.Task;
import freelance_job_exchange.tasks_and_responses_management.exceptions.EmptyServerResponseException;
import freelance_job_exchange.tasks_and_responses_management.exceptions.ErrorResponseException;
import freelance_job_exchange.tasks_and_responses_management.exceptions.ForbiddenActionException;
import freelance_job_exchange.tasks_and_responses_management.exceptions.NotFoundTaskException;
import freelance_job_exchange.tasks_and_responses_management.service.TaskService;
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
@RequestMapping("/tasks")
public class TaskController
{
    private final TaskService taskService;
    private final UserInfoUtil userInfo = new UserInfoUtil();
    private final MyEmailSender emailSender = new MyEmailSender();

    @PostMapping("/addTask")
    public ResponseEntity<?> addNewTask(@RequestHeader("Authorization") String authHeader, TaskRequest task)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException, ForbiddenActionException {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserCustomer(author))
            throw new ForbiddenActionException();
        task.setAuthor(author.getId());
        Task taskToSave = taskService.taskRequestToTaskAtPublicationMoment(task);
        taskService.saveTask(taskToSave);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/editTask")
    public ResponseEntity<?> editTask(@RequestHeader("Authorization") String authHeader, UUID taskId)
            throws NotFoundTaskException,
            EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserCustomer(author))
            throw new ForbiddenActionException();
        Task task = taskService.getTaskById(taskId);
        taskService.editTaskInfo(task, author.getId());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/getAllActualTasks")
    public List<TaskResponse> getAllActualTasks()
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException, ForbiddenActionException
    {
        List<TaskResponse> tasksRes = taskService.tasksToTasksResponses(taskService.getAllActualTasks());
        return tasksRes;
    }

    @GetMapping("/getAllActualCustomersTasks")
    public List<TaskResponse> getAllActualTasksByCustomer(@RequestHeader("Authorization") String authHeader)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException, ForbiddenActionException {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserCustomer(author))
            throw new ForbiddenActionException();
        List<TaskResponse> tasksRes = taskService.tasksToTasksResponses(taskService.getAllCustomersTasks(author.getId()));
        return tasksRes;
    }

    @GetMapping("/getAllClosedCustomersTasks")
    public List<TaskResponse> getAllClosedTasksByCustomer(@RequestHeader("Authorization") String authHeader)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException, ForbiddenActionException {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserCustomer(author))
            throw new ForbiddenActionException();
        List<TaskResponse> tasksRes = taskService.tasksToTasksResponses(taskService.getAllClosedCustomersTasks(author.getId()));
        return tasksRes;
    }

    @PutMapping("/closeTask")
    public ResponseEntity<?> closeTask(@RequestHeader("Authorization") String authHeader, UUID taskId)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException,
            NotFoundTaskException
    {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserCustomer(author))
            throw new ForbiddenActionException();
        if(!author.getId().equals(taskService.getTaskById(taskId).getCustomerId()))
            throw new ForbiddenActionException();
        taskService.closeTask(taskId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/resumeTask")
    public ResponseEntity<?> resumeTask(@RequestHeader("Authorization") String authHeader, UUID taskId)
            throws ForbiddenActionException,
            NotFoundTaskException,
            EmptyServerResponseException,
            ErrorResponseException,
            IOException
    {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserCustomer(author))
            throw new ForbiddenActionException();
        if(!author.getId().equals(taskService.getTaskById(taskId).getCustomerId()))
            throw new ForbiddenActionException();
        taskService.resumeTask(taskId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/blockTask")
    public ResponseEntity<?> blockTask(@RequestHeader("Authorization") String authHeader, UUID taskId)
            throws NotFoundTaskException, EmptyServerResponseException, ErrorResponseException, IOException, ForbiddenActionException {
        User author = userInfo.getMyProfileInfo(authHeader);
        if(!userInfo.isUserAdmin(author))
            throw new ForbiddenActionException();
        taskService.blockTask(taskId);
        Task task = taskService.getTaskById(taskId);
        String email = userInfo.getUserEmail(task.getCustomerId());
        emailSender.sendMessageAboutBlockTask(email);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    //************************************************ EXCEPTIONS HANDLERS ************************************************//
    @ExceptionHandler(ForbiddenActionException.class)
    private ResponseEntity<?> handleForbiddenActionException(ForbiddenActionException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(NotFoundTaskException.class)
    private ResponseEntity<?> handleNotFoundTaskException(NotFoundTaskException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(EmptyServerResponseException.class)
    private ResponseEntity<?> handleEmptyServerResponseException(EmptyServerResponseException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ErrorResponseException.class)
    private ResponseEntity<?> handleErrorResponseException(ErrorResponseException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(IOException.class)
    private ResponseEntity<?> handleIOException(IOException ex)
    {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }
}
