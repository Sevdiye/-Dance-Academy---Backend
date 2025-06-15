//package org.example.danceacademy.controller;
//
//import org.example.danceacademy.controller.dto.category.CreateCategoryRequest;
//import org.example.danceacademy.persistence.jpa.JpaCategory;
//import org.example.danceacademy.persistence.jpa.entity.CategoryEntity;
//import org.junit.jupiter.api.Tag;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.http.MediaType;
//import org.springframework.test.web.servlet.MockMvc;
//
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//
//@SpringBootTest
//@AutoConfigureMockMvc
//
//@Tag("integration")
//class CategoryControllerTest {
//
////    @Autowired
////    private MockMvc mockMvc;
////
////    @Autowired
////    private JpaCategory categoryJpaRepository;
////
////    @Autowired
////    private ObjectMapper objectMapper;
////
////    @Test
////    void createCategoryShouldReturn201WithId() throws Exception {
////        CreateCategoryRequest request = new CreateCategoryRequest();
////        request.setName("Hip Hop");
////
////        mockMvc.perform(post("/categories")
////                        .contentType(MediaType.APPLICATION_JSON)
////                        .content(objectMapper.writeValueAsString(request)))
////                .andExpect(status().isCreated())
////                .andExpect(jsonPath("$.categoryId").exists());
////    }
////
////    @Test
////    void getCategoryByIdShouldReturn200WhenExists() throws Exception {
////        var saved = categoryJpaRepository.save(new CategoryEntity(null, "Salsa")
////);
////
////        mockMvc.perform(get("/categories/" + saved.getId()))
////                .andExpect(status().isOk())
////                .andExpect(jsonPath("$.categoryName").value("Salsa"));
////    }
////
////    @Test
////    void getCategoryByIdShouldReturn404WhenNotFound() throws Exception {
////        mockMvc.perform(get("/categories/9999"))
////                .andExpect(status().isNotFound());
////    }
//}
