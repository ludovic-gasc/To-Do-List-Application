package com.geekster.project.ToDo.Application.Repository;

import com.geekster.project.ToDo.Application.Entity.Todo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("TodoRepo — tests unitaires")
class TodoRepoTest {

    private List<Todo> backingList;
    private TodoRepo todoRepo;

    @BeforeEach
    void setUp() {
        backingList = new ArrayList<>();
        todoRepo    = new TodoRepo(backingList);
    }

    // -------------------------------------------------------------------------
    // getMyTodos
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("getMyTodos()")
    class GetMyTodos {

        @Test
        @DisplayName("retourne la même instance de liste que celle injectée")
        void shouldReturnTheInjectedList() {
            assertThat(todoRepo.getMyTodos()).isSameAs(backingList);
        }

        @Test
        @DisplayName("retourne une liste vide à l'initialisation")
        void shouldBeEmptyOnInit() {
            assertThat(todoRepo.getMyTodos()).isEmpty();
        }
    }

    // -------------------------------------------------------------------------
    // addTodos
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("addTodos()")
    class AddTodos {

        @Test
        @DisplayName("ajoute un todo à la liste")
        void shouldAddOneTodo() {
            Todo todo = new Todo(1, "Apprendre Java", false);

            todoRepo.addTodos(todo);

            assertThat(todoRepo.getMyTodos()).hasSize(1).containsExactly(todo);
        }

        @Test
        @DisplayName("ajoute plusieurs todos dans l'ordre d'insertion")
        void shouldAddMultipleTodosInOrder() {
            Todo t1 = new Todo(1, "Tâche 1", false);
            Todo t2 = new Todo(2, "Tâche 2", true);

            todoRepo.addTodos(t1);
            todoRepo.addTodos(t2);

            assertThat(todoRepo.getMyTodos()).containsExactly(t1, t2);
        }
    }

    // -------------------------------------------------------------------------
    // deleteTodos
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("deleteTodos()")
    class DeleteTodos {

        @Test
        @DisplayName("supprime le todo passé en paramètre")
        void shouldRemoveTheGivenTodo() {
            Todo t1 = new Todo(1, "Tâche 1", false);
            Todo t2 = new Todo(2, "Tâche 2", true);
            backingList.add(t1);
            backingList.add(t2);

            todoRepo.deleteTodos(t1);

            assertThat(todoRepo.getMyTodos()).hasSize(1).containsExactly(t2);
        }

        @Test
        @DisplayName("ne lève pas d'exception si le todo n'existe pas dans la liste")
        void shouldNotThrowWhenTodoNotPresent() {
            Todo ghost = new Todo(99, "Fantôme", false);

            // ne doit pas lever d'exception
            todoRepo.deleteTodos(ghost);

            assertThat(todoRepo.getMyTodos()).isEmpty();
        }

        @Test
        @DisplayName("la liste est vide après suppression du seul todo")
        void shouldBeEmptyAfterDeletingOnlyTodo() {
            Todo solo = new Todo(1, "Solo", true);
            backingList.add(solo);

            todoRepo.deleteTodos(solo);

            assertThat(todoRepo.getMyTodos()).isEmpty();
        }
    }
}
