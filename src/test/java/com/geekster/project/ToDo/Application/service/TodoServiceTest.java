package com.geekster.project.ToDo.Application.service;

import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Repository.TodoRepo;
import com.geekster.project.ToDo.Application.Service.TodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TodoService — unit tests")
class TodoServiceTest {

    @Mock
    private TodoRepo todoRepo;

    @InjectMocks
    private TodoService todoService;

    private Todo todoDone;
    private Todo todoPending;

    @BeforeEach
    void setUp() {
        todoDone    = new Todo(1, "Acheter du lait", true);
        todoPending = new Todo(2, "Faire du sport",  false);
    }

    // -------------------------------------------------------------------------
    // getAllTodos
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("getAllTodos()")
    class GetAllTodos {

        @Test
        @DisplayName("returns the full list provided by the repo")
        void shouldReturnAllTodos() {
            List<Todo> expected = Arrays.asList(todoDone, todoPending);
            when(todoRepo.getMyTodos()).thenReturn(expected);

            List<Todo> result = todoService.getAllTodos();

            assertThat(result).hasSize(2).containsExactlyInAnyOrder(todoDone, todoPending);
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("returns an empty list when the repo is empty")
        void shouldReturnEmptyListWhenNoTodos() {
            when(todoRepo.getMyTodos()).thenReturn(Collections.emptyList());

            List<Todo> result = todoService.getAllTodos();

            assertThat(result).isEmpty();
        }
    }

    // -------------------------------------------------------------------------
    // getallDoneTodos
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("getallDoneTodos()")
    class GetDoneTodos {

        @Test
        @DisplayName("returns only completed todos")
        void shouldReturnOnlyDoneTodos() {
            when(todoRepo.getMyTodos()).thenReturn(Arrays.asList(todoDone, todoPending));

            List<Todo> result = todoService.getallDoneTodos();

            assertThat(result).hasSize(1).containsExactly(todoDone);
        }

        @Test
        @DisplayName("returns an empty list when no todo is completed")
        void shouldReturnEmptyWhenNoneDone() {
            when(todoRepo.getMyTodos()).thenReturn(Collections.singletonList(todoPending));

            List<Todo> result = todoService.getallDoneTodos();

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("returns all todos when all are completed")
        void shouldReturnAllWhenAllDone() {
            Todo anotherDone = new Todo(3, "Lire un livre", true);
            when(todoRepo.getMyTodos()).thenReturn(Arrays.asList(todoDone, anotherDone));

            List<Todo> result = todoService.getallDoneTodos();

            assertThat(result).hasSize(2);
        }
    }

    // -------------------------------------------------------------------------
    // getAllNotDoneTodos
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("getAllNotDoneTodos()")
    class GetNotDoneTodos {

        @Test
        @DisplayName("returns only pending todos")
        void shouldReturnOnlyPendingTodos() {
            when(todoRepo.getMyTodos()).thenReturn(Arrays.asList(todoDone, todoPending));

            List<Todo> result = todoService.getAllNotDoneTodos();

            assertThat(result).hasSize(1).containsExactly(todoPending);
        }

        @Test
        @DisplayName("returns an empty list when all todos are completed")
        void shouldReturnEmptyWhenAllDone() {
            when(todoRepo.getMyTodos()).thenReturn(Collections.singletonList(todoDone));

            List<Todo> result = todoService.getAllNotDoneTodos();

            assertThat(result).isEmpty();
        }
    }

    // -------------------------------------------------------------------------
    // addTodos
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("addTodos()")
    class AddTodos {

        @Test
        @DisplayName("delegates the addition to the repo and returns the confirmation message")
        void shouldAddTodoAndReturnMessage() {
            Todo newTodo = new Todo(3, "Nouvelle tâche", false);

            String result = todoService.addTodos(newTodo);

            assertThat(result).isEqualTo("New Todo Added");
            verify(todoRepo, times(1)).addTodos(newTodo);
        }
    }

    // -------------------------------------------------------------------------
    // updateTodoStatus
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("updateTodoStatus()")
    class UpdateTodoStatus {

        @Test
        @DisplayName("updates the status of an existing todo")
        void shouldUpdateStatusWhenIdFound() {
            List<Todo> todos = new ArrayList<>(Collections.singletonList(todoPending));
            when(todoRepo.getMyTodos()).thenReturn(todos);

            String result = todoService.updateTodoStatus(2, true);

            assertThat(result).isEqualTo("Status updated for id: 2");
            assertThat(todoPending.isTodoDoneStatus()).isTrue();
        }

        @Test
        @DisplayName("returns an error message when the id does not exist")
        void shouldReturnErrorMessageWhenIdNotFound() {
            when(todoRepo.getMyTodos()).thenReturn(Collections.singletonList(todoDone));

            String result = todoService.updateTodoStatus(99, true);

            assertThat(result).isEqualTo("Todo Id not Found");
        }

        @Test
        @DisplayName("can mark a completed todo back to pending")
        void shouldAllowMarkingDoneAsPending() {
            List<Todo> todos = new ArrayList<>(Collections.singletonList(todoDone));
            when(todoRepo.getMyTodos()).thenReturn(todos);

            String result = todoService.updateTodoStatus(1, false);

            assertThat(result).isEqualTo("Status updated for id: 1");
            assertThat(todoDone.isTodoDoneStatus()).isFalse();
        }
    }

    // -------------------------------------------------------------------------
    // removeTodo
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("removeTodo()")
    class RemoveTodo {

        @Test
        @DisplayName("deletes the existing todo and returns the confirmation message")
        void shouldRemoveTodoWhenIdFound() {
            List<Todo> mutableList = new ArrayList<>(Collections.singletonList(todoDone));
            when(todoRepo.getMyTodos()).thenReturn(mutableList);

            String result = todoService.removeTodo(1);

            assertThat(result).isEqualTo("Todo deleted");
            verify(todoRepo, times(1)).deleteTodos(todoDone);
        }

        @Test
        @DisplayName("returns an error message when the todo does not exist")
        void shouldReturnErrorWhenIdNotFound() {
            when(todoRepo.getMyTodos()).thenReturn(Collections.emptyList());

            String result = todoService.removeTodo(42);

            assertThat(result).isEqualTo("The Todo u want to delete does not exist");
            verify(todoRepo, never()).deleteTodos(any());
        }
    }

    // -------------------------------------------------------------------------
    // searchTodos
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("searchTodos()")
    class SearchTodos {

        @Test
        @DisplayName("returns the todo whose name is an exact match for the keyword")
        void exactMatchReturnsOneTodo() {
            when(todoRepo.getMyTodos()).thenReturn(Arrays.asList(todoDone, todoPending));

            List<Todo> result = todoService.searchTodos("Faire du sport");

            assertThat(result).hasSize(1).containsExactly(todoPending);
        }

        @Test
        @DisplayName("search is case-insensitive (SPORT matches 'Faire du sport')")
        void caseInsensitiveMatch() {
            when(todoRepo.getMyTodos()).thenReturn(Arrays.asList(todoDone, todoPending));

            List<Todo> result = todoService.searchTodos("SPORT");

            assertThat(result).hasSize(1)
                    .extracting(Todo::getName)
                    .containsExactly("Faire du sport");
        }

        @Test
        @DisplayName("substring keyword matching a common word returns multiple todos")
        void substringMatchReturnsMultiple() {
            when(todoRepo.getMyTodos()).thenReturn(Arrays.asList(todoDone, todoPending));

            // "Acheter du lait" and "Faire du sport" both contain "du"
            List<Todo> result = todoService.searchTodos("du");

            assertThat(result).hasSize(2).containsExactlyInAnyOrder(todoDone, todoPending);
        }

        @Test
        @DisplayName("returns an empty list when no todo matches the keyword")
        void noMatchReturnsEmpty() {
            when(todoRepo.getMyTodos()).thenReturn(Arrays.asList(todoDone, todoPending));

            List<Todo> result = todoService.searchTodos("xyz123");

            assertThat(result).isEmpty();
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("returns the full list when the keyword is an empty string")
        void emptyKeywordReturnsAll() {
            List<Todo> all = Arrays.asList(todoDone, todoPending);
            when(todoRepo.getMyTodos()).thenReturn(all);

            List<Todo> result = todoService.searchTodos("");

            assertThat(result).hasSize(2).containsExactlyInAnyOrder(todoDone, todoPending);
        }

        @Test
        @DisplayName("returns the full list when the keyword is null")
        void nullKeywordReturnsAll() {
            List<Todo> all = Arrays.asList(todoDone, todoPending);
            when(todoRepo.getMyTodos()).thenReturn(all);

            List<Todo> result = todoService.searchTodos(null);

            assertThat(result).hasSize(2).containsExactlyInAnyOrder(todoDone, todoPending);
        }

        @Test
        @DisplayName("returns the full list when the keyword is whitespace only")
        void whitespaceOnlyKeywordReturnsAll() {
            List<Todo> all = Arrays.asList(todoDone, todoPending);
            when(todoRepo.getMyTodos()).thenReturn(all);

            List<Todo> result = todoService.searchTodos("   ");

            assertThat(result).hasSize(2);
        }

        @Test
        @DisplayName("always returns an empty list when the repo is empty, regardless of keyword")
        void emptyRepoAlwaysReturnsEmpty() {
            when(todoRepo.getMyTodos()).thenReturn(Collections.emptyList());

            List<Todo> result = todoService.searchTodos("sport");

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("single-character keyword filters correctly")
        void singleCharacterKeyword() {
            when(todoRepo.getMyTodos()).thenReturn(Arrays.asList(todoDone, todoPending));

            // Only "Acheter du lait" contains 'l'
            List<Todo> result = todoService.searchTodos("l");

            assertThat(result).hasSize(1)
                    .extracting(Todo::getName)
                    .containsExactly("Acheter du lait");
        }

        @Test
        @DisplayName("keyword equal to the full name matches exactly one todo")
        void keywordEqualToFullNameMatchesExactlyOne() {
            when(todoRepo.getMyTodos()).thenReturn(Arrays.asList(todoDone, todoPending));

            List<Todo> result = todoService.searchTodos("Acheter du lait");

            assertThat(result).hasSize(1).containsExactly(todoDone);
        }

        // --- Unicode / special characters ---

        @Test
        @DisplayName("Unicode — finds a todo whose name contains an emoji 🏋️")
        void unicodeEmojiInTodoName() {
            Todo emojiTodo = new Todo(3, "🏋️ Aller à la salle de sport", false);
            when(todoRepo.getMyTodos()).thenReturn(Arrays.asList(todoDone, todoPending, emojiTodo));

            List<Todo> result = todoService.searchTodos("🏋️");

            assertThat(result).hasSize(1)
                    .extracting(Todo::getName)
                    .containsExactly("🏋️ Aller à la salle de sport");
        }

        @Test
        @DisplayName("Unicode — finds a todo whose name contains accented characters (é, à, ç)")
        void unicodeAccentedCharacters() {
            Todo accentedTodo = new Todo(4, "Préparer la réunion — café ☕", false);
            when(todoRepo.getMyTodos()).thenReturn(Arrays.asList(todoDone, accentedTodo));

            List<Todo> result = todoService.searchTodos("réunion");

            assertThat(result).hasSize(1)
                    .extracting(Todo::getName)
                    .containsExactly("Préparer la réunion — café ☕");
        }

        @Test
        @DisplayName("Unicode — case-insensitive match on accented characters (MÉDITER → Méditer)")
        void unicodeCaseInsensitiveAccented() {
            Todo accentedTodo = new Todo(5, "Méditer chaque matin", false);
            when(todoRepo.getMyTodos()).thenReturn(Collections.singletonList(accentedTodo));

            List<Todo> result = todoService.searchTodos("MÉDITER");

            assertThat(result).hasSize(1)
                    .extracting(Todo::getName)
                    .containsExactly("Méditer chaque matin");
        }

        @Test
        @DisplayName("Unicode — finds a todo whose name contains CJK characters (Japanese)")
        void unicodeCJKCharacters() {
            Todo japaneseTodo = new Todo(6, "日本語のタスク", false);
            when(todoRepo.getMyTodos()).thenReturn(Arrays.asList(todoDone, japaneseTodo));

            List<Todo> result = todoService.searchTodos("タスク");

            assertThat(result).hasSize(1)
                    .extracting(Todo::getName)
                    .containsExactly("日本語のタスク");
        }

        @Test
        @DisplayName("Unicode — keyword with regex metacharacters ('$', '(', ')') does not throw")
        void regexMetacharactersInKeywordAreHandledSafely() {
            Todo specialTodo = new Todo(7, "Pay 100$ bill (urgent)", false);
            when(todoRepo.getMyTodos()).thenReturn(Collections.singletonList(specialTodo));

            // '$', '(', ')' are regex metacharacters — must not throw since we use contains(), not regex
            List<Todo> result = todoService.searchTodos("100$");

            assertThat(result).hasSize(1)
                    .extracting(Todo::getName)
                    .containsExactly("Pay 100$ bill (urgent)");
        }

        @Test
        @DisplayName("Unicode — em dash (—) as keyword separator is matched correctly")
        void emDashSeparatorInName() {
            Todo dashTodo = new Todo(8, "Sprint review — Q3 2025", false);
            when(todoRepo.getMyTodos()).thenReturn(Collections.singletonList(dashTodo));

            List<Todo> result = todoService.searchTodos("—");

            assertThat(result).hasSize(1)
                    .extracting(Todo::getName)
                    .containsExactly("Sprint review — Q3 2025");
        }
    }
}
