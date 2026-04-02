package freelance_job_exchange.tasks_and_responses_management.service;

import freelance_job_exchange.tasks_and_responses_management.DTO.TaskRequest;
import freelance_job_exchange.tasks_and_responses_management.DTO.TaskResponse;
import freelance_job_exchange.tasks_and_responses_management.entity.Task;
import freelance_job_exchange.tasks_and_responses_management.entity.statuses.TaskStatus;
import freelance_job_exchange.tasks_and_responses_management.exceptions.EmptyServerResponseException;
import freelance_job_exchange.tasks_and_responses_management.exceptions.ErrorResponseException;
import freelance_job_exchange.tasks_and_responses_management.exceptions.ForbiddenActionException;
import freelance_job_exchange.tasks_and_responses_management.exceptions.NotFoundTaskException;
import freelance_job_exchange.tasks_and_responses_management.repository.TaskRepository;
import freelance_job_exchange.tasks_and_responses_management.userManagement.UserInfoUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@Service("taskService")
public class TaskService
{
    private final TaskRepository taskRepository;

    public List<Task> getAllTasks()
    {
        return taskRepository.findAll();
    }

    public Task getTaskById(UUID id) throws NotFoundTaskException {
        for (Task task : getAllTasks())
        {
            if (task.getId().equals(id) && task.getIsBlocked() == false)
                return task;
        }
        throw new NotFoundTaskException();
    }

    public List<Task> getAllActualTasks()
    {
        List<Task> actualTasks = new ArrayList<>();

        for(Task task : getAllTasks())
        {
            if(task.getIsBlocked() == false && task.getStatus().equals(TaskStatus.SEARCHING_CONTRACTORS))
                actualTasks.add(task);
        }
        return actualTasks;
    }

    public void blockTask(UUID id) throws NotFoundTaskException {
        Task task = getTaskById(id);
        task.setIsBlocked(true);
        saveTask(task);
    }

    public List<Task> getAllCustomersTasks(UUID userId) //все размещённые заказчиком задания
    {
        List<Task> customersTasks = new ArrayList<>();

        for(Task task : getAllActualTasks())
        {
            if(task.getCustomerId().equals(userId))
                customersTasks.add(task);
        }
        return customersTasks;
    }

    public Task saveTask(Task task)
    {
        taskRepository.save(task);
        return task;
    }

    public Task editTaskInfo(Task task, UUID userId) throws ForbiddenActionException {
        if (task.getCustomerId().equals(userId))
            return saveTask(task);
        else
            throw new ForbiddenActionException();
    }

    public List<Task> getAllClosedCustomersTasks(UUID customerId)
    {
        List<Task> customersClosedTasks = new ArrayList<>();

        for(Task task : getAllTasks())
        {
            if(task.getCustomerId().equals(customerId) && task.getCustomerId().equals(customerId))
                customersClosedTasks.add(task);
        }
        return customersClosedTasks;
    }

    public Task closeTask(UUID taskId) throws NotFoundTaskException {
        Task task = getTaskById(taskId);
        task.setStatus(TaskStatus.CLOSED);
        saveTask(task);
        return task;
    }

    public Task resumeTask(UUID taskId) throws NotFoundTaskException {
        Task task = getTaskById(taskId);
        task.setStatus(TaskStatus.SEARCHING_CONTRACTORS);
        saveTask(task);
        return task;
    }

    public Task taskRequestToTaskAtPublicationMoment(TaskRequest t)
    {
        Task task = new Task();
        task.setName(t.getName());
        task.setDescription(t.getDescription());
        task.setCustomerId(t.getAuthor());
        task.setPublicationDate(new Date());
        task.setIsBlocked(false);
        task.setCost(t.getCost());
        task.setStatus(TaskStatus.SEARCHING_CONTRACTORS);
        return task;
    }

    public TaskResponse taskToTaskResponse(Task t) throws EmptyServerResponseException, ErrorResponseException, IOException, ForbiddenActionException {
        TaskResponse taskResponse = new TaskResponse();
        taskResponse.setName(t.getName());
        taskResponse.setDescription(t.getDescription());
        taskResponse.setCost(t.getCost());
        taskResponse.setPublicationDate(t.getPublicationDate());
        String userLogin = new UserInfoUtil().getUserLogin(t.getCustomerId());
        taskResponse.setId(t.getId());
        taskResponse.setAuthor(userLogin);
        return taskResponse;
    }

    public List<TaskResponse> tasksToTasksResponses(List<Task> list) throws EmptyServerResponseException, ErrorResponseException, IOException, ForbiddenActionException {
        List<TaskResponse> tasksRes = new ArrayList<>();
        for(Task t : list)
        {
            tasksRes.add(taskToTaskResponse(t));
        }
        return tasksRes;
    }
}
