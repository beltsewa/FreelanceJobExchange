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
@RequestMapping("/tasks")
public class TaskController
{
    private final TaskService taskService;
    private final UserInfoUtil userInfo = new UserInfoUtil();
    private final MyEmailSender emailSender = new MyEmailSender();

    @Operation(summary = "Создание задачи", description = "Требуется авторизация подтверждённым аккаунтом с ролью CUSTOMER. На вход в параметрах автора не указывать!")
    @PostMapping("/addTask")
    public ResponseEntity<?> addNewTask(@RequestHeader("Authorization") String authHeader, @RequestBody TaskRequest task)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException, ForbiddenActionException
    {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotCustomerForbiddenException(author);
        task.setAuthor(author.getId());
        Task taskToSave = taskService.taskRequestToTaskAtPublicationMoment(task);
        taskService.saveTask(taskToSave);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(summary = "Изменение задачи", description = "Требуется авторизация подтверждённым аккаунтом с ролью CUSTOMER. На вход в параметрах автора не указывать!")
    @PutMapping("/editTask")
    public ResponseEntity<?> editTask(@RequestHeader("Authorization") String authHeader, @RequestParam UUID taskId)
            throws NotFoundTaskException,
            EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotCustomerForbiddenException(author);
        Task task = taskService.getTaskById(taskId);
        taskService.editTaskInfo(task, author.getId());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(summary = "Получение всех актуальных задач", description = "Для всех пользователей")
    @GetMapping("/getAllActualTasks")
    public ResponseEntity<?> getAllActualTasks()
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        List<Task> tasks = taskService.getAllActualTasks();
        List<TaskResponse> tasksRes = taskService.tasksToTasksResponses(tasks);
        if(tasksRes.size()==0)
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        return new ResponseEntity<>(tasksRes, HttpStatus.OK);
    }

    @Operation(summary = "Получение всех актуальных задач конкретного авторизованного пользователя", description = "Требуется авторизация подтверждённым аккаунтом с ролью CUSTOMER")
    @GetMapping("/getAllActualCustomersTasks")
    public List<TaskResponse> getAllActualTasksByCustomer(@RequestHeader("Authorization") String authHeader)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException, ForbiddenActionException
    {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotCustomerForbiddenException(author);
        List<TaskResponse> tasksRes = taskService.tasksToTasksResponses(taskService.getAllCustomersTasks(author.getId()));
        return tasksRes;
    }

    @Operation(summary = "Получение всех закрытых пользователем задач", description = "Требуется авторизация подтверждённым аккаунтом с ролью CUSTOMER")
    @GetMapping("/getAllClosedCustomersTasks")
    public List<TaskResponse> getAllClosedTasksByCustomer(@RequestHeader("Authorization") String authHeader)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException, ForbiddenActionException
    {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotCustomerForbiddenException(author);
        List<TaskResponse> tasksRes = taskService.tasksToTasksResponses(taskService.getAllClosedCustomersTasks(author.getId()));
        return tasksRes;
    }

    @Operation(summary = "Закрыть задачу", description = "Требуется авторизация подтверждённым аккаунтом с ролью CUSTOMER. В параметрах id задачи")
    @PutMapping("/closeTask")
    public ResponseEntity<?> closeTask(@RequestHeader("Authorization") String authHeader, @RequestParam UUID taskId)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException,
            NotFoundTaskException
    {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotCustomerForbiddenException(author);
        if(!author.getId().equals(taskService.getTaskById(taskId).getCustomerId()))
            throw new ForbiddenActionException();
        taskService.closeTask(taskId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(summary = "Возобновление закрытой задачи", description = "Требуется авторизация подтверждённым аккаунтом с ролью CUSTOMER")
    @PutMapping("/resumeTask")
    public ResponseEntity<?> resumeTask(@RequestHeader("Authorization") String authHeader, @RequestParam UUID taskId)
            throws ForbiddenActionException,
            NotFoundTaskException,
            EmptyServerResponseException,
            ErrorResponseException,
            IOException
    {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotCustomerForbiddenException(author);
        if(!author.getId().equals(taskService.getTaskById(taskId).getCustomerId()))
            throw new ForbiddenActionException();
        taskService.resumeTask(taskId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(summary = "Блокировка задачи", description = "Требуется авторизация под аккаунтом с ролью ADMIN")
    @PostMapping("/blockTask")
    public ResponseEntity<?> blockTask(@RequestHeader("Authorization") String authHeader, @RequestParam UUID taskId)
            throws NotFoundTaskException, EmptyServerResponseException, ErrorResponseException, IOException, ForbiddenActionException
    {
        User author = userInfo.authentificateUser(authHeader);
        userInfo.ifNotAdminForbiddenException(author);
        Task task = taskService.getTaskById(taskId);
        taskService.blockTask(taskId);
        String email = userInfo.getUserEmail(task.getCustomerId(), authHeader);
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
