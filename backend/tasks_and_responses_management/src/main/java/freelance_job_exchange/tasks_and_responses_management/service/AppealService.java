package freelance_job_exchange.tasks_and_responses_management.service;

import freelance_job_exchange.tasks_and_responses_management.DTO.AppealRequest;
import freelance_job_exchange.tasks_and_responses_management.DTO.AppealResponse;
import freelance_job_exchange.tasks_and_responses_management.entity.Appeal;
import freelance_job_exchange.tasks_and_responses_management.entity.statuses.AppealStatus;
import freelance_job_exchange.tasks_and_responses_management.exceptions.EmptyServerResponseException;
import freelance_job_exchange.tasks_and_responses_management.exceptions.ErrorResponseException;
import freelance_job_exchange.tasks_and_responses_management.exceptions.ForbiddenActionException;
import freelance_job_exchange.tasks_and_responses_management.exceptions.NotFoundAppealException;
import freelance_job_exchange.tasks_and_responses_management.repository.AppealRepository;
import freelance_job_exchange.tasks_and_responses_management.userManagement.UserInfoUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@Service("appealService")
public class AppealService
{
    private final AppealRepository appealRepository;

    public void saveAppeal(Appeal appeal)
    {
        appealRepository.save(appeal);
    }

    public List<Appeal> getAllAppeals()
    {
        return appealRepository.findAll();
    }

    public List<Appeal> getAllActualAppeals()
    {
        List<Appeal> actualAppeals = new ArrayList<>();
        for (Appeal a : getAllAppeals())
        {
            if(a.getStatus().equals(AppealStatus.NEW))
                actualAppeals.add(a);
        }
        return actualAppeals;
    }

    public List<Appeal> getAllActualAppealsByUser(UUID userId)
    {
        List<Appeal> actualAppeals = new ArrayList<>();
        for (Appeal a : getAllAppeals())
        {
            if(a.getStatus().equals(AppealStatus.NEW) && a.getAuthor().equals(userId))
                actualAppeals.add(a);
        }
        return actualAppeals;
    }

    public void closeAppeal(UUID appealId) throws NotFoundAppealException {
        Appeal a = getAppealById(appealId);
        a.setStatus(AppealStatus.CLOSED);
        saveAppeal(a);
    }

    public Appeal getAppealById(UUID id) throws NotFoundAppealException {
        for (Appeal appeal : getAllActualAppeals())
        {
            if (appeal.getId().equals(id))
                return appeal;
        }
        throw new NotFoundAppealException();
    }

    public Appeal appealRequestToAppeal(AppealRequest appealRequest)
    {
        Appeal appeal = new Appeal();
        appeal.setAuthor(appealRequest.getAuthor());
        appeal.setTheme(appealRequest.getTheme());
        appeal.setDescription(appealRequest.getDescription());
        appeal.setPublicationDate(new Date());
        appeal.setStatus(AppealStatus.NEW);
        return appeal;
    }

    public AppealResponse appealToAppealResponse(Appeal appeal) throws EmptyServerResponseException, ErrorResponseException, IOException, ForbiddenActionException
    {
        AppealResponse appealResponse = new AppealResponse();
        appealResponse.setId(appeal.getId());
        String login = new UserInfoUtil().getUserLogin(appeal.getAuthor());
        appealResponse.setAuthor(login);
        appealResponse.setTheme(appeal.getTheme());
        appealResponse.setDescription(appeal.getDescription());
        appealResponse.setPublicationDate(appeal.getPublicationDate());
        return appealResponse;
    }

    public List<AppealResponse> appealsToAppealsResponses(List<Appeal> list) throws EmptyServerResponseException, ErrorResponseException, IOException, ForbiddenActionException {
        List<AppealResponse> res = new ArrayList<>();
        for(Appeal a : list)
        {
            res.add(appealToAppealResponse(a));
        }
        return res;
    }
}
