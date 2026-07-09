# [FEATURE] Search Todos by Name

**Type:** Feature  
**Priority:** Medium  
**Component:** API / TodoService  

---

## Summary

As a user, I want to search for todos by keyword so that I can quickly find relevant tasks without scrolling through the entire list.

---

## Background

Currently the API only exposes three read endpoints:

| Endpoint | Description |
|---|---|
| `GET /todos` | Returns all todos |
| `GET /Todo/done` | Returns completed todos |
| `GET /Todo/pending` | Returns pending todos |

There is no way to filter todos by their name. As the list grows, this becomes a usability problem. A search endpoint fills that gap with minimal added complexity.

---

## User Story

> **As a** user of the To-Do API,  
> **I want** to search todos by a keyword present in their name,  
> **So that** I can quickly retrieve relevant tasks without fetching the entire list.

---

## Acceptance Criteria

- [ ] A new endpoint `GET /todos/search?q={keyword}` is available.
- [ ] The search is **case-insensitive** (e.g., `q=sport` matches `"Faire du Sport"`).
- [ ] Returns only todos whose `name` **contains** the keyword as a substring.
- [ ] Returns an **empty array** `[]` when no todo matches (HTTP 200, not 404).
- [ ] Returns the **full list** when `q` is an empty string or blank.
- [ ] The existing endpoints (`/todos`, `/Todo/done`, `/Todo/pending`) remain **unchanged**.

---

## API Contract

### Request

```
GET /todos/search?q=sport
```

| Parameter | Type   | Required | Description                         |
|-----------|--------|----------|-------------------------------------|
| `q`       | String | Yes      | Keyword to search in the todo name  |

### Response — 200 OK

```json
[
  {
    "todoId": 2,
    "name": "Faire du sport",
    "todoDoneStatus": false
  }
]
```

---

## Implementation Notes

- Add `searchTodos(String keyword)` method in `TodoService` — iterate `todoRepo.getMyTodos()` and filter using `String#toLowerCase().contains(keyword.toLowerCase())`.
- Add `GET /todos/search` handler in `TodoControl` with `@RequestParam String q`.
- No changes required to `TodoRepo`, `Todo` entity, or `BeanManufacturer`.

---

## Out of Scope

- Searching by status or ID.
- Pagination of results.
- Persistent storage — the in-memory list is sufficient for this feature.
