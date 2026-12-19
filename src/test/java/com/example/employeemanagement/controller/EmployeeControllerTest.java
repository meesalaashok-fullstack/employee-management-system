
package com.example.employeemanagement.controller;

import com.example.employeemanagement.dto.EmployeeRequest;
import com.example.employeemanagement.dto.EmployeeResponse;
import com.example.employeemanagement.service.EmployeeService;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    @Test
    void shouldReturnOkWhenGetAllEmployees() throws Exception {

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk());
    }


    @Test
    void shouldCreateEmployeeSuccessfully() throws Exception {

        EmployeeResponse response = new EmployeeResponse(
                1L,
                "Ashok",
                "Kumar",
                "ashok@gmail.com",
                1L,
                "IT",
                50000.0,
                java.time.LocalDate.of(2026, 1, 1),
                "Bangalore, Karnataka",
                "9876543210",
                LocalDate.parse("2000-05-15"),
                "Male",
                "/uploads/profiles/ashok.jpg",
                "Ramesh - 9876543211",
                "Java Full Stack Developer",
                "ACTIVE"
        );

        Mockito.when(employeeService.saveEmployee(
                Mockito.any(EmployeeRequest.class)
        )).thenReturn(response);

        String requestJson = """
            {
                "firstName": "Ashok",
                "lastName": "Kumar",
                "email": "ashok@gmail.com",
                "departmentId": 1,
                "salary": 50000,
                "joiningDate": "2026-01-01",
                "address": "Bangalore, Karnataka",
                 "phoneNumber": "9876543210",
                 "dateOfBirth": "2000-05-15",
                 "gender": "Male",
                 "profilePhoto": "/uploads/profiles/ashok.jpg",
                 "emergencyContact": "Ramesh - 9876543211",
                 "designation": "Java Full Stack Developer",
                 "employmentStatus": "ACTIVE"
            }
            """;

        mockMvc.perform(
                        post("/api/employees")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestJson)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Ashok"))
                .andExpect(jsonPath("$.email").value("ashok@gmail.com"));
    }


    @Test
    void shouldReturnBadRequestForInvalidEmployee() throws Exception {

        String invalidRequest = """
            {
                "firstName": "",
                "lastName": "Kumar",
                "email": "wrong-email",
                "departmentName": "",
                "salary": -5000,
                "joiningDate": null,
                "address": "",
                "phoneNumber": "abc",
                "dateOfBirth": "2020-01-01",
                "gender": "Male",
                "profilePhoto": "",
                "emergencyContact": "",
                "designation": "",
                "employmentStatus": "UNKNOWN"
            }
            """;

        mockMvc.perform(
                        post("/api/employees")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidRequest)
                )
                .andExpect(status().isBadRequest());
    }


}
