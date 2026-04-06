package freelance_job_exchange.tasks_and_responses_management.userManagement;

import com.fasterxml.jackson.databind.ObjectMapper;
import freelance_job_exchange.tasks_and_responses_management.exceptions.EmptyServerResponseException;
import freelance_job_exchange.tasks_and_responses_management.exceptions.ErrorResponseException;
import freelance_job_exchange.tasks_and_responses_management.exceptions.ForbiddenActionException;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.UUID;

public class UserInfoUtil
{
    static final Logger logger = LoggerFactory.getLogger(UserInfoUtil.class);
    public User authentificateUser(String authHeader) throws ForbiddenActionException, EmptyServerResponseException, ErrorResponseException, IOException {
        if (authHeader == null)
            throw new ForbiddenActionException();
        User author = getMyProfileInfo(authHeader);
        return author;
    }

    public void ifNotCustomerForbiddenException(User author) throws ForbiddenActionException {
        if(!isUserCustomer(author))
            throw new ForbiddenActionException();
    }

    public void ifNotCustomerOrContractorForbiddenException(User author) throws ForbiddenActionException {
        if(!isUserCustomer(author) && !isUserContractor(author))
            throw new ForbiddenActionException();
    }

    public void ifNotContractorForbiddenException(User author) throws ForbiddenActionException {
        if(!isUserContractor(author))
            throw new ForbiddenActionException();
    }

    public void ifNotAdminForbiddenException(User author) throws ForbiddenActionException {
        if(!isUserAdmin(author))
            throw new ForbiddenActionException();
    }

    private final String USER_SERVICE_HOST_DOCKER = "http://172.17.0.1:8080";
    private final String USER_SERVICE_HOST_LOCAL = USER_SERVICE_HOST_DOCKER;
//    private final String USER_SERVICE_HOST_LOCAL = "http://localhost:8080";

    public User getMyProfileInfo(String authentificationToken)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException,
            ForbiddenActionException
    {
        ObjectMapper objectMapper = new ObjectMapper();
        URL url = new URL(USER_SERVICE_HOST_LOCAL+"/users/getMyProfileInfoIfConfirmed");
        String result = doRequest(url, authentificationToken);
        //String res = result.replace("\"", "");
        if (result == "" || result == null)
            throw new EmptyServerResponseException();
        User user = objectMapper.readValue(result, User.class);
        return user;
    }

    public String getUserLogin(UUID id)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException, ForbiddenActionException {
        URL url = new URL(USER_SERVICE_HOST_LOCAL+"/users/getLoginById?id="+id);
        String result = doRequest(url, null);
        String res = result.replace("\"", "");
        if (res == "" || res == null)
            throw new EmptyServerResponseException();
        return res;
    }

    public String getUserEmail(UUID id, String auth)
            throws EmptyServerResponseException,
            ErrorResponseException,
            IOException, ForbiddenActionException {
        URL url = new URL(USER_SERVICE_HOST_LOCAL+"/users/getUserEmailById?id="+id);
        String result = doRequest(url, auth);
        String res = result.replace("\"", "");
        if (res == "" || res == null)
            throw new EmptyServerResponseException();
        return res;
    }

    private final String ROLE_CUSTOMER = "CUSTOMER";
    private final String ROLE_CONTRACTOR = "CONTRACTOR";
    private final String ROLE_ADMIN = "ADMIN";

    private Boolean isUserContractor(User user)
    {
        if(user.getRole().equals(ROLE_CONTRACTOR))
            return true;
        return false;
    }

    private Boolean isUserCustomer(User user)
    {
        if(user.getRole().equals(ROLE_CUSTOMER))
            return true;
        return false;
    }

    private Boolean isUserAdmin(User user) {
        if (user.getRole().equals(ROLE_ADMIN))
            return true;
        return false;
    }

    private String doRequest(URL url, String authentificationToken)
            throws ErrorResponseException,
            IOException, ForbiddenActionException {
        StringBuilder response = new StringBuilder();
        HttpURLConnection connection = null;
        connection = (HttpURLConnection) url.openConnection();
        connection.setRequestProperty("Authorization", authentificationToken);
        connection.setRequestMethod("GET");
        // 4. Устанавливаем таймаут соединения (5 секунд)
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        // 5. Получаем код ответа
        int statusCode = connection.getResponseCode();
        // 6. Читаем ответ
        BufferedReader reader;
        if (statusCode == 200)
        {
            reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null)
            {
                response.append(line);
            }
            reader.close();
            connection.disconnect();
            return response.toString();
        }
        if(statusCode == 403)
        {
//            reader = new BufferedReader(new InputStreamReader(connection.getErrorStream()));
//            String line;
//            while ((line = reader.readLine()) != null)
//            {
//                response.append(line);
//            }
//            reader.close();
//            connection.disconnect();
            throw new ForbiddenActionException(response.toString());
        }
        else
        {
//            reader = new BufferedReader(new InputStreamReader(connection.getErrorStream()));
//            String line;
//            while ((line = reader.readLine()) != null)
//            {
//                response.append(line);
//            }
//            reader.close();
//            connection.disconnect();
            logger.error(response.toString());
            throw new ErrorResponseException(response.toString());
        }
    }
}