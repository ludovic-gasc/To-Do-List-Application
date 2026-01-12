package com.geekster.project.ToDo.Application;

import com.geekster.project.ToDo.Application.Entity.Todo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires pour l'entité Todo
 * Objectif de couverture: 100%
 */
@DisplayName("Tests de l'Entité Todo")
class TodoEntityTest {

    @Test
    @DisplayName("Création d'un Todo avec le constructeur complet")
    void testTodoCreationWithAllArgs() {
        // Given
        Integer id = 1;
        String name = "Test Task";
        boolean status = false;

        // When
        Todo todo = new Todo(id, name, status);

        // Then
        assertThat(todo).isNotNull();
        assertThat(todo.getTodoId()).isEqualTo(id);
        assertThat(todo.getName()).isEqualTo(name);
        assertThat(todo.isTodoDoneStatus()).isEqualTo(status);
    }

    @Test
    @DisplayName("Création d'un Todo avec le constructeur sans arguments")
    void testTodoCreationNoArgs() {
        // When
        Todo todo = new Todo();

        // Then
        assertThat(todo).isNotNull();
        assertThat(todo.getTodoId()).isNull();
        assertThat(todo.getName()).isNull();
        assertThat(todo.isTodoDoneStatus()).isFalse();
    }

    @Test
    @DisplayName("Test des getters et setters")
    void testGettersAndSetters() {
        // Given
        Todo todo = new Todo();

        // When
        todo.setTodoId(42);
        todo.setName("New Task");
        todo.setTodoDoneStatus(true);

        // Then
        assertThat(todo.getTodoId()).isEqualTo(42);
        assertThat(todo.getName()).isEqualTo("New Task");
        assertThat(todo.isTodoDoneStatus()).isTrue();
    }

    @Test
    @DisplayName("Test de equals() avec des objets identiques")
    void testEqualsWithIdenticalObjects() {
        // Given
        Todo todo1 = new Todo(1, "Task", false);
        Todo todo2 = new Todo(1, "Task", false);

        // Then
        assertThat(todo1).isEqualTo(todo2);
        assertThat(todo1.hashCode()).isEqualTo(todo2.hashCode());
    }

    @Test
    @DisplayName("Test de equals() avec des objets différents")
    void testEqualsWithDifferentObjects() {
        // Given
        Todo todo1 = new Todo(1, "Task 1", false);
        Todo todo2 = new Todo(2, "Task 2", true);

        // Then
        assertThat(todo1).isNotEqualTo(todo2);
    }

    @Test
    @DisplayName("Test de equals() avec null")
    void testEqualsWithNull() {
        // Given
        Todo todo = new Todo(1, "Task", false);

        // Then
        assertThat(todo).isNotEqualTo(null);
    }

    @Test
    @DisplayName("Test de equals() avec le même objet")
    void testEqualsWithSameObject() {
        // Given
        Todo todo = new Todo(1, "Task", false);

        // Then
        assertThat(todo).isEqualTo(todo);
    }

    @Test
    @DisplayName("Test de toString()")
    void testToString() {
        // Given
        Todo todo = new Todo(1, "Test Task", false);

        // When
        String result = todo.toString();

        // Then
        assertThat(result).contains("1");
        assertThat(result).contains("Test Task");
        assertThat(result).contains("false");
    }

    @Test
    @DisplayName("Test avec ID null")
    void testTodoWithNullId() {
        // Given & When
        Todo todo = new Todo(null, "Task", false);

        // Then
        assertThat(todo.getTodoId()).isNull();
        assertThat(todo.getName()).isEqualTo("Task");
    }

    @Test
    @DisplayName("Test avec name null")
    void testTodoWithNullName() {
        // Given & When
        Todo todo = new Todo(1, null, false);

        // Then
        assertThat(todo.getTodoId()).isEqualTo(1);
        assertThat(todo.getName()).isNull();
    }

    @Test
    @DisplayName("Test avec name vide")
    void testTodoWithEmptyName() {
        // Given & When
        Todo todo = new Todo(1, "", false);

        // Then
        assertThat(todo.getName()).isEmpty();
    }

    @Test
    @DisplayName("Test avec name contenant uniquement des espaces")
    void testTodoWithWhitespaceName() {
        // Given & When
        Todo todo = new Todo(1, "   ", false);

        // Then
        assertThat(todo.getName()).isEqualTo("   ");
    }

    @Test
    @DisplayName("Test du statut par défaut")
    void testTodoStatusDefaultValue() {
        // Given & When
        Todo todo = new Todo(1, "Task", false);

        // Then
        assertThat(todo.isTodoDoneStatus()).isFalse();
    }

    @Test
    @DisplayName("Test de modification après création")
    void testTodoModificationAfterCreation() {
        // Given
        Todo todo = new Todo(1, "Original", false);

        // When
        todo.setTodoId(2);
        todo.setName("Modified");
        todo.setTodoDoneStatus(true);

        // Then
        assertThat(todo.getTodoId()).isEqualTo(2);
        assertThat(todo.getName()).isEqualTo("Modified");
        assertThat(todo.isTodoDoneStatus()).isTrue();
    }

    @Test
    @DisplayName("Test avec ID négatif")
    void testTodoWithNegativeId() {
        // Given & When
        Todo todo = new Todo(-1, "Task", false);

        // Then
        assertThat(todo.getTodoId()).isEqualTo(-1);
    }

    @Test
    @DisplayName("Test avec ID zéro")
    void testTodoWithZeroId() {
        // Given & When
        Todo todo = new Todo(0, "Task", false);

        // Then
        assertThat(todo.getTodoId()).isEqualTo(0);
    }

    @Test
    @DisplayName("Test avec ID maximum")
    void testTodoWithMaxIntegerId() {
        // Given & When
        Todo todo = new Todo(Integer.MAX_VALUE, "Task", false);

        // Then
        assertThat(todo.getTodoId()).isEqualTo(Integer.MAX_VALUE);
    }

    @Test
    @DisplayName("Test avec ID minimum")
    void testTodoWithMinIntegerId() {
        // Given & When
        Todo todo = new Todo(Integer.MIN_VALUE, "Task", false);

        // Then
        assertThat(todo.getTodoId()).isEqualTo(Integer.MIN_VALUE);
    }

    @Test
    @DisplayName("Test avec name très long")
    void testTodoWithVeryLongName() {
        // Given
        String longName = "A".repeat(10000);

        // When
        Todo todo = new Todo(1, longName, false);

        // Then
        assertThat(todo.getName()).hasSize(10000);
    }

    @Test
    @DisplayName("Test avec caractères Unicode")
    void testTodoWithUnicodeCharacters() {
        // Given
        String unicodeName = "Tâche avec émojis 🎉🔥💯 et accents éàù";

        // When
        Todo todo = new Todo(1, unicodeName, false);

        // Then
        assertThat(todo.getName()).isEqualTo(unicodeName);
    }

    @Test
    @DisplayName("Test avec caractères spéciaux")
    void testTodoWithSpecialCharacters() {
        // Given
        String specialName = "<script>alert('xss')</script> & \"quotes\" 'single'";

        // When
        Todo todo = new Todo(1, specialName, false);

        // Then
        assertThat(todo.getName()).isEqualTo(specialName);
    }

    @Test
    @DisplayName("Test avec caractères de nouvelle ligne")
    void testTodoWithNewlineCharacters() {
        // Given
        String nameWithNewlines = "Line 1\nLine 2\rLine 3\r\nLine 4";

        // When
        Todo todo = new Todo(1, nameWithNewlines, false);

        // Then
        assertThat(todo.getName()).isEqualTo(nameWithNewlines);
    }

    @Test
    @DisplayName("Test de changement de statut multiple fois")
    void testTodoStatusToggle() {
        // Given
        Todo todo = new Todo(1, "Task", false);

        // When & Then
        assertThat(todo.isTodoDoneStatus()).isFalse();

        todo.setTodoDoneStatus(true);
        assertThat(todo.isTodoDoneStatus()).isTrue();

        todo.setTodoDoneStatus(false);
        assertThat(todo.isTodoDoneStatus()).isFalse();

        todo.setTodoDoneStatus(true);
        assertThat(todo.isTodoDoneStatus()).isTrue();
    }

    @Test
    @DisplayName("Test de hashCode() cohérence")
    void testHashCodeConsistency() {
        // Given
        Todo todo = new Todo(1, "Task", false);

        // When
        int hashCode1 = todo.hashCode();
        int hashCode2 = todo.hashCode();

        // Then
        assertThat(hashCode1).isEqualTo(hashCode2);
    }

    @Test
    @DisplayName("Test de hashCode() avec objets égaux")
    void testHashCodeWithEqualObjects() {
        // Given
        Todo todo1 = new Todo(1, "Task", false);
        Todo todo2 = new Todo(1, "Task", false);

        // Then
        assertThat(todo1.hashCode()).isEqualTo(todo2.hashCode());
    }

    @Test
    @DisplayName("Test avec tous les champs null")
    void testTodoWithAllNullFields() {
        // Given & When
        Todo todo = new Todo(null, null, false);

        // Then
        assertThat(todo.getTodoId()).isNull();
        assertThat(todo.getName()).isNull();
        assertThat(todo.isTodoDoneStatus()).isFalse();
    }

    @Test
    @DisplayName("Test de création avec statut true")
    void testTodoCreationWithTrueStatus() {
        // Given & When
        Todo todo = new Todo(1, "Completed Task", true);

        // Then
        assertThat(todo.isTodoDoneStatus()).isTrue();
    }

    @Test
    @DisplayName("Test avec name contenant SQL injection")
    void testTodoWithSQLInjectionAttempt() {
        // Given
        String sqlInjection = "'; DROP TABLE todos; --";

        // When
        Todo todo = new Todo(1, sqlInjection, false);

        // Then
        assertThat(todo.getName()).isEqualTo(sqlInjection);
    }

    @Test
    @DisplayName("Test avec name contenant path traversal")
    void testTodoWithPathTraversal() {
        // Given
        String pathTraversal = "../../etc/passwd";

        // When
        Todo todo = new Todo(1, pathTraversal, false);

        // Then
        assertThat(todo.getName()).isEqualTo(pathTraversal);
    }
}

// Made with Bob
