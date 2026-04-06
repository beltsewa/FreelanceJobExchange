package tests;

import freelance_job_exchange.tasks_and_responses_management.DTO.TaskRequest;
import freelance_job_exchange.tasks_and_responses_management.TasksAndResponsesManagementApplication;
import freelance_job_exchange.tasks_and_responses_management.controller.TaskController;
import freelance_job_exchange.tasks_and_responses_management.exceptions.EmptyServerResponseException;
import freelance_job_exchange.tasks_and_responses_management.exceptions.ErrorResponseException;
import freelance_job_exchange.tasks_and_responses_management.exceptions.ForbiddenActionException;
import freelance_job_exchange.tasks_and_responses_management.userManagement.User;
import freelance_job_exchange.tasks_and_responses_management.userManagement.UserInfoUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class TasksControllerTesting
{
    static final Logger logger = LoggerFactory.getLogger(TasksControllerTesting.class);
    String customerAuthToken;
    String contractorAuthToken;
    User customer;
    @BeforeEach
    public void setUp()
            throws IOException, EmptyServerResponseException, ForbiddenActionException, ErrorResponseException {
        UserInfoUtil userUtil = Mockito.mock(UserInfoUtil.class);
        String jsonInputStringCustomer = "{\"login\": \"customer\", \"password\": \"customer123\"}";
        String jsonInputStringContractor = "{\"login\": \"contractor\", \"password\": \"contractor123\"}";
        URL url = new URL("http://localhost:8080/login");
        customerAuthToken = doConnection(url, jsonInputStringCustomer);
        contractorAuthToken = doConnection(url, jsonInputStringContractor);


        //customer = userUtil.authentificateUser(authToken);

    }

    @Test
    public void testToAddTask()
            throws ForbiddenActionException,
            EmptyServerResponseException,
            ErrorResponseException,
            IOException
    {
        TaskController taskController = Mockito.mock(TaskController.class);
        taskController.addNewTask(customerAuthToken, new TaskRequest("Задание 1", "Опсиание задания 1", 100.00));

    }

    private String doConnection(URL url, String inputJson) throws IOException, EmptyServerResponseException {
        String authToken;
        HttpURLConnection connection = null;
        connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");

        // 4. Устанавливаем таймаут соединения (5 секунд)
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        StringBuilder response;
        try (DataOutputStream outputStream = new DataOutputStream(connection.getOutputStream()))
        {
            outputStream.write(inputJson.getBytes(StandardCharsets.UTF_8));
        }
        // 5. Получаем код ответа
        int statusCode = connection.getResponseCode();
        // 6. Читаем ответ
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)))
        {
            response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null)
            {
                response.append(line);
            }
            logger.info("Ответ сервера: " + response.toString());
        }

        String token = "";
        if(statusCode == 200)
        {
            authToken = response.toString().replace("token: ", "Bearer ").replaceAll("\"", "");
            return authToken;
        }
        else
            throw new EmptyServerResponseException();
    }
}
