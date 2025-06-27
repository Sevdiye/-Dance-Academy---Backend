package org.example.danceacademy.business.impl;

import org.example.danceacademy.controller.dto.statistics.CategoryBookingCountDTO;
import org.example.danceacademy.controller.dto.statistics.CategoryOccupancyDTO;
import org.example.danceacademy.domain.Category;
import org.example.danceacademy.persistence.CategoryRepository;
import org.example.danceacademy.persistence.DanceClassRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("unit")
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private DanceClassRepository danceClassRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private Category category1;
    private Category category2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        category1 = Category.builder().id(1L).name("Ballet").build();
        category2 = Category.builder().id(2L).name("Hip-Hop").build();
    }

    @Test
    void getAllCategories_shouldReturnAllCategories() {
        List<Category> categories = Arrays.asList(category1, category2);
        when(categoryRepository.getAll()).thenReturn(categories);

        List<Category> result = categoryService.getAllCategories();

        assertEquals(2, result.size());
        assertTrue(result.contains(category1));
        assertTrue(result.contains(category2));
        verify(categoryRepository, times(1)).getAll();
    }

    @Test
    void getCategoryById_shouldReturnCategoryWhenExists() {
        when(categoryRepository.get(1L)).thenReturn(Optional.of(category1));

        Optional<Category> result = categoryService.getCategoryById(1L);

        assertTrue(result.isPresent());
        assertEquals(category1, result.get());
        verify(categoryRepository, times(1)).get(1L);
    }

    @Test
    void getCategoryById_shouldReturnEmptyWhenNotExists() {
        when(categoryRepository.get(99L)).thenReturn(Optional.empty());

        Optional<Category> result = categoryService.getCategoryById(99L);

        assertFalse(result.isPresent());
        verify(categoryRepository, times(1)).get(99L);
    }

    @Test
    void createCategory_shouldCreateAndReturnCategoryWithId() {
        Category newCategory = Category.builder().name("Jazz").build();
        when(categoryRepository.create(newCategory)).thenReturn(10L);

        Category result = categoryService.createCategory(newCategory);

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals("Jazz", result.getName());
        verify(categoryRepository, times(1)).create(newCategory);
    }

    @Test
    void updateCategory_shouldCallRepositoryUpdate() {
        when(categoryRepository.get(category1.getId())).thenReturn(Optional.of(category1));
        categoryService.updateCategory(category1);

        verify(categoryRepository, times(1)).update(category1);
    }

    @Test
    void deleteCategory_shouldCallRepositoryDelete() {

        when(categoryRepository.get(1L)).thenReturn(Optional.of(category1));
        when(danceClassRepository.existsByCategoryId(1L)).thenReturn(false);

        categoryService.deleteCategory(1L);

        verify(categoryRepository, times(1)).delete(1L);
    }


    @Test
    void isCategoryUsed_shouldReturnTrueWhenDanceClassesExist() {
        when(danceClassRepository.existsByCategoryId(1L)).thenReturn(true);

        boolean result = categoryService.isCategoryUsed(1L);

        assertTrue(result);
        verify(danceClassRepository, times(1)).existsByCategoryId(1L);
    }

    @Test
    void isCategoryUsed_shouldReturnFalseWhenNoDanceClassesExist() {
        when(danceClassRepository.existsByCategoryId(1L)).thenReturn(false);

        boolean result = categoryService.isCategoryUsed(1L);

        assertFalse(result);
        verify(danceClassRepository, times(1)).existsByCategoryId(1L);
    }

    @Test
    void getBookingCountPerCategory_shouldReturnDTOList() {
        List<Object[]> rawData = List.of(
                new Object[]{"Ballet", 5L},
                new Object[]{"Hip-Hop", 10L}
        );
        when(categoryRepository.getBookingCountPerCategory()).thenReturn(rawData);

        List<CategoryBookingCountDTO> result = categoryService.getBookingCountPerCategory();

        assertEquals(2, result.size());
        assertEquals("Ballet", result.get(0).getCategory());
        assertEquals(5L, result.get(0).getBookingCount());
        assertEquals("Hip-Hop", result.get(1).getCategory());
        assertEquals(10L, result.get(1).getBookingCount());
        verify(categoryRepository, times(1)).getBookingCountPerCategory();
    }

    @Test
    void getAverageOccupancyPerCategory_shouldReturnDTOList() {
        List<Object[]> rawData = List.of(
                new Object[]{"Ballet", 0.75},
                new Object[]{"Hip-Hop", 0.60}
        );
        when(categoryRepository.getAverageOccupancyPerCategory()).thenReturn(rawData);

        List<CategoryOccupancyDTO> result = categoryService.getAverageOccupancyPerCategory();

        assertEquals(2, result.size());
        assertEquals("Ballet", result.get(0).getCategory());
        assertEquals(0.75, result.get(0).getAvgOccupancy());
        assertEquals("Hip-Hop", result.get(1).getCategory());
        assertEquals(0.60, result.get(1).getAvgOccupancy());
        verify(categoryRepository, times(1)).getAverageOccupancyPerCategory();
    }



}
