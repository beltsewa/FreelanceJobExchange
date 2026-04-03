package freelance_job_exchange.tasks_and_responses_management.service;

import freelance_job_exchange.tasks_and_responses_management.DTO.AppealResponse;
import freelance_job_exchange.tasks_and_responses_management.DTO.ResponseAppealDTO;
import freelance_job_exchange.tasks_and_responses_management.DTO.ResponseDTO;
import freelance_job_exchange.tasks_and_responses_management.DTO.ResponseTaskDTO;
import freelance_job_exchange.tasks_and_responses_management.MyEmailSender;
import freelance_job_exchange.tasks_and_responses_management.entity.Appeal;
import freelance_job_exchange.tasks_and_responses_management.entity.Response;
import freelance_job_exchange.tasks_and_responses_management.entity.Task;
import freelance_job_exchange.tasks_and_responses_management.entity.statuses.AppealStatus;
import freelance_job_exchange.tasks_and_responses_management.entity.statuses.ResponseStatus;
import freelance_job_exchange.tasks_and_responses_management.exceptions.*;
import freelance_job_exchange.tasks_and_responses_management.repository.ResponseRepository;
import freelance_job_exchange.tasks_and_responses_management.userManagement.User;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@Service("responseService")
public class ResponseService
{
    private final AppealService appealService;
    private final TaskService taskService;
    private final ResponseRepository responseRepository;


    public List<Response> getAllActualResponses()
    {
        List<Response> res = new ArrayList<>();
        for(Response response : responseRepository.findAll())
        {
            if(response.getStatus().equals(ResponseStatus.PROCESS))
            {
                res.add(response);
            }
        }
        return res;
    }

    public void saveResponse(Response response)
    {
        responseRepository.save(response);
    }

    public Response getResponseById(UUID responseId)
            throws NotFoundResponseException
    {
        Response responseRes = null;
        for(Response response : getAllActualResponses())
        {
            if(response.getId().equals(responseId))
                responseRes = response;
        }
        if (responseRes == null)
            throw new NotFoundResponseException();
        return responseRes;
    }

    public Response addResponseToTask(Response response)
            throws ForbiddenActionException,
            CanNotCreateTaskResponseException
    {
        if(response.getAppeal()!=null)
            throw new ForbiddenActionException();
        if(response.getAuthorId() == null || response.getTask() == null)
            throw new CanNotCreateTaskResponseException();
        saveResponse(response);
        return response;
    }

    public Response addResponseToAppeal(Response response)
            throws CanNotCreateAppealResponseException,
            ForbiddenActionException
    {
        if(response.getAppeal()==null && response.getTask() == null)
            throw new CanNotCreateAppealResponseException();
//        if(response.getAuthorId() == null)
//            throw new ForbiddenActionException();
        saveResponse(response);
        return response;
    }

    //все задания которые делает исполнитель
    public List<Response> getAllContractorsTasksResponses(UUID contractorId)
    {
        List<Response> res = new ArrayList<>();
        for (Response response : getAllActualResponses())
        {
            if(response.getAuthorId().equals(contractorId) && response.getTask()!=null)
            {
                res.add(response);
            }
        }
        return res;
    }

    //все ответы на все обращения пользователя
    public List<Response> getAllUsersAppealsResponses(UUID userId)
    {
        List<Response> res = new ArrayList<>();
        //перебираем все ответы
        for (Response response : getAllActualResponses())
        {
            //если ответ именно на обращение
            if(response.getAppeal() != null)
            {
                //все обращения пользователя
                for (Appeal appeal : appealService.getAllActualAppealsByUser(userId))
                {
                    //находим среди ответов на обращения ответ именно на текущее обращение (то есть обращение из числа сделанных данным пользовталеем)
                    if (appeal.equals(response.getAppeal()))
                    {
                        res.add(response);
                    }
                }
            }
        }
        return res;
    }

    //все отклики на задание
    public List<Response> getAllResponsesToTask(Task task, UUID author)
    {
        List<Response> res = new ArrayList<>();
        for (Response response : getAllActualResponses())
        {
            if(response.getTask()!=null)
            {
                if (response.getTask().equals(task) && task.getCustomerId().equals(author))
                    res.add(response);
            }
        }
        return res;
    }

    //все отклики на все задания пользователя
    public List<Response> getAllResponsesToAllCustomersTasks(UUID customerId)
    {
        List<Response> res = new ArrayList<>();
        for (Task task : taskService.getAllCustomersTasks(customerId))
        {
            for(Response r : getAllResponsesToTask(task, customerId))
            {
                res.add(r);
            }
        }
        return res;
    }

    //отметить отклик на задание как выполненый
    public void closeTaskResponse(UUID responseId, UUID customerId)
            throws NotFoundResponseException,
            ForbiddenActionException,
            CanNotCloseResponseException
    {
        Response response = getResponseById(responseId);
        if(!response.getTask().getCustomerId().equals(customerId))
            throw new ForbiddenActionException();
        if(response.getTask() == null)
            throw new CanNotCloseResponseException();
        if(getResponseById(responseId) == null)
            throw new NotFoundResponseException();
        response.setStatus(ResponseStatus.DONE);
        saveResponse(response);

    }

    //отметить отклик на задание как выполненый
    public void canselTaskResponse(UUID responseId, UUID customerId)
            throws NotFoundResponseException,
            ForbiddenActionException,
            CanNotCloseResponseException
    {
        Response response = getResponseById(responseId);
        if(!response.getTask().getCustomerId().equals(customerId))
            throw new ForbiddenActionException();
        if(response.getTask() == null)
            throw new CanNotCloseResponseException();
        if(getResponseById(responseId) == null)
            throw new NotFoundResponseException();
        response.setStatus(ResponseStatus.CANCEL);
        saveResponse(response);

    }

    //отметить отклик на обращение и само обращение как решённые
    public void closeAppealResponse(UUID responseId)
            throws NotFoundResponseException,
            NotFoundAppealException,
            CanNotCloseResponseException
    {
        Response response = getResponseById(responseId);
        if(response.getTask() == null)
            throw new CanNotCloseResponseException();
        if(getResponseById(responseId) == null)
            throw new NotFoundResponseException();
        if(response.getAppeal() != null)
        {
            response.setStatus(ResponseStatus.DONE);
            appealService.closeAppeal(response.getAppeal().getId());
        }
    }

    //отменить отклик на задание
    public void cancelResponse(UUID responseId, UUID customerId)
            throws NotFoundResponseException {
        Response response = getResponseById(responseId);
        if(response.getAuthorId().equals(customerId))
        {
            response.setStatus(ResponseStatus.CANCEL);
        }
    }

    public Response responseDTOToResponseWhenPublishing(ResponseDTO responseDTO)
            throws NotFoundAppealException,
            NotFoundTaskException,
            InvalidResponseException
    {
        Response res = new Response();
        res.setStatus(ResponseStatus.PROCESS);
        res.setPublicationDate(new Date());
        if((responseDTO.getAppealId() == null && responseDTO.getTaskId() == null) || (responseDTO.getAppealId() != null && responseDTO.getTaskId() != null))
            throw new InvalidResponseException();
        if(responseDTO.getAppealId() != null)
        {
            Appeal appeal = appealService.getAppealById(responseDTO.getAppealId());
            res.setAppeal(appeal);
        }
        if(responseDTO.getTaskId() != null)
        {
            Task task = taskService.getTaskById(responseDTO.getTaskId());
            res.setTask(task);
        }

        res.setAuthorId(responseDTO.getAuthorId());

        res.setComment(responseDTO.getComment());
        return res;
    }

    public ResponseTaskDTO responseToResponseTaskDTO(Response response)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        ResponseTaskDTO responseTaskDTO = new ResponseTaskDTO();
        responseTaskDTO.setId(response.getId());
        responseTaskDTO.setComment(response.getComment());
        responseTaskDTO.setTask(taskService.taskToTaskResponse(response.getTask()));
        responseTaskDTO.setAuthorId(response.getAuthorId());
        return responseTaskDTO;
    }

    public ResponseAppealDTO responseToResponseAppealDTO(Response response) throws ForbiddenActionException, EmptyServerResponseException, ErrorResponseException, IOException {
        ResponseAppealDTO responseAppealDTO = new ResponseAppealDTO();
        responseAppealDTO.setComment(response.getComment());
        responseAppealDTO.setAuthorId(response.getAuthorId());
        responseAppealDTO.setAppeal(appealService.appealToAppealResponse(response.getAppeal()));
        return responseAppealDTO;
    }
}
