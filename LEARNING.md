Here’s a step-by-step **Spring Boot + Spring for GraphQL** book catalog. We’ll use an in-memory list first, so you can focus on how schema fields connect to Java code.

## 1. Create the Spring Boot project

In [Spring Initializr](https://start.spring.io/), choose:

- **Maven**
- **Java**
- Your preferred Java version and Spring Boot version
- Dependencies: **Spring for GraphQL** and **Spring Web**

Spring Boot needs the GraphQL starter plus a web starter to serve GraphQL over HTTP. The endpoint is `POST /graphql` by default. [Spring Boot GraphQL reference](https://docs.spring.io/spring-boot/reference/web/spring-graphql.html)

## 2. Define the GraphQL schema

Create:

`src/main/resources/graphql/schema.graphqls`

```graphql
type Book {
  id: ID!
  title: String!
  author: String!
  publishedYear: Int!
}

type Query {
  books: [Book!]!
  bookById(id: ID!): Book
}

type Mutation {
  addBook(title: String!, author: String!, publishedYear: Int!): Book!
}
```

The schema is the API contract:

- `Query` reads data.
- `Mutation` changes data.
- `!` means a value cannot be null.
- `ID` is GraphQL’s identifier type.

Spring Boot automatically loads `.graphqls` files from `src/main/resources/graphql`. [Spring Boot GraphQL reference](https://docs.spring.io/spring-boot/reference/web/spring-graphql.html)

## 3. Create the Java `Book` type

Create a package such as `com.example.bookcatalog`, then add `Book.java`:

```java
package com.example.bookcatalog;

public record Book(
    String id,
    String title,
    String author,
    int publishedYear
) {}
```

A Java record is a concise way to hold the data returned by GraphQL.

## 4. Add a simple in-memory service

Create `BookService.java`:

```java
package com.example.bookcatalog;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BookService {
    private final List<Book> books = new ArrayList<>(List.of(
        new Book("1", "Dune", "Frank Herbert", 1965),
        new Book("2", "The Left Hand of Darkness", "Ursula K. Le Guin", 1969)
    ));

    public List<Book> findAll() {
        return List.copyOf(books);
    }

    public Optional<Book> findById(String id) {
        return books.stream()
            .filter(book -> book.id().equals(id))
            .findFirst();
    }

    public Book add(String title, String author, int publishedYear) {
        Book book = new Book(
            UUID.randomUUID().toString(),
            title,
            author,
            publishedYear
        );
        books.add(book);
        return book;
    }
}
```

This service keeps the data and operations out of the GraphQL controller. The list is in memory, so it resets whenever the app restarts.

## 5. Connect schema fields to Java methods

Create `BookController.java`:

```java
package com.example.bookcatalog;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @QueryMapping
    public List<Book> books() {
        return bookService.findAll();
    }

    @QueryMapping
    public Book bookById(@Argument String id) {
        return bookService.findById(id).orElse(null);
    }

    @MutationMapping
    public Book addBook(
        @Argument String title,
        @Argument String author,
        @Argument int publishedYear
    ) {
        return bookService.add(title, author, publishedYear);
    }
}
```

`@QueryMapping` connects a Java method to a field under GraphQL’s `Query`. `@MutationMapping` does the same for `Mutation`. `@Argument` reads values supplied by the client.

## 6. Run the app

Start it from your IDE or run:

```bash
./mvnw spring-boot:run
```

Spring GraphQL serves requests at `http://localhost:8080/graphql` by default. [Spring Boot GraphQL reference](https://docs.spring.io/spring-boot/reference/web/spring-graphql.html)

## 7. Try a query

Send this request to `/graphql` using your GraphQL IDE or an HTTP client:

```graphql
query {
  books {
    id
    title
    author
  }
}
```

Notice that the client selected `id`, `title`, and `author`. It didn’t ask for `publishedYear`, so GraphQL doesn’t include that field in the response.

Try fetching a single book:

```graphql
query {
  bookById(id: "1") {
    title
    publishedYear
  }
}
```

## 8. Try a mutation

```graphql
mutation {
  addBook(
    title: "A Wizard of Earthsea"
    author: "Ursula K. Le Guin"
    publishedYear: 1968
  ) {
    id
    title
  }
}
```

The fields inside `addBook`’s braces control which fields the mutation returns.

## 9. Extend the project

Once these basics work, a useful next sequence is:

1. Add input validation for book details.
2. Replace the in-memory list with Spring Data JPA and a database.
3. Add pagination to `books`.
4. Add an `Author` type and a `books` field to it.
5. Learn batching and `@BatchMapping` if fetching related data causes many database queries.

The key practice is tracing one field all the way through: **schema field → annotated Java method → service → returned data**.


# Detailed explanation of GraphQL schema:

This is a **GraphQL schema**. It defines the kinds of data your API exposes and the operations a client can call. It’s a contract between the client and your Spring application.

Here it is formatted normally:

```graphql
type Book {
  id: ID!
  title: String!
  author: String!
  publishedYear: Int!
}

type Query {
  books: [Book!]!
  bookById(id: ID!): Book
}

type Mutation {
  addBook(title: String!, author: String!, publishedYear: Int!): Book!
}
```

## `type Book`

```graphql
type Book {
  id: ID!
  title: String!
  author: String!
  publishedYear: Int!
}
```

`Book` is an object type. It describes the fields available on a book. It doesn’t define how the book is stored; your Spring code provides the actual values.

- `id` uses the GraphQL `ID` type, commonly used for identifiers. It is often represented as a string, even when the underlying ID looks numeric.
- `title` and `author` are strings.
- `publishedYear` is an integer.
- The `!` after each type means the field is **non-null**. If the API returns a `Book`, GraphQL expects every listed field to have a value.

For example, a client can request some or all of these fields:

```graphql
{
  books {
    id
    title
  }
}
```

The client chooses the response fields. The schema says which fields are available.

## `type Query`

```graphql
type Query {
  books: [Book!]!
  bookById(id: ID!): Book
}
```

`Query` defines read operations. In Spring GraphQL, Java methods annotated with `@QueryMapping` usually resolve these fields.

### `books: [Book!]!`

This field returns a list of books.

Read the type from the inside out:

- `Book!` means each item in the list must be a non-null `Book`.
- `[Book!]` means the list contains non-null books. The list itself could be null.
- `[Book!]!` adds a final `!`, meaning the list itself cannot be null either.

So the result must be a list, though it can be empty. Every item in it must be a book.

### `bookById(id: ID!): Book`

This field looks up one book by its ID.

- `id: ID!` declares a required argument named `id`, with GraphQL type `ID`.
- The return type is `Book`, without `!`, so the result may be null. That allows the API to return no book when the requested ID does not exist.

A query could look like this:

```graphql
query {
  bookById(id: "1") {
    title
    author
  }
}
```

The quotes are used because GraphQL IDs are commonly passed as strings.

## `type Mutation`

```graphql
type Mutation {
  addBook(title: String!, author: String!, publishedYear: Int!): Book!
}
```

`Mutation` defines an operation that changes data. Here, `addBook` accepts the new book’s details and returns the created book.

- `title: String!` requires a title.
- `author: String!` requires an author.
- `publishedYear: Int!` requires a whole number for the year.
- `: Book!` means the mutation must return a book, not null.

A client might call it like this:

```graphql
mutation {
  addBook(
    title: "A Wizard of Earthsea"
    author: "Ursula K. Le Guin"
    publishedYear: 1968
  ) {
    id
    title
  }
}
```

The client supplies all required arguments, then selects the fields it wants back. The schema allows a `Book` to have several fields; that doesn’t mean every operation automatically returns all of them.

In Spring, the schema typically connects to methods like `books()`, `bookById(id)`, and `addBook(...)` in a `@Controller`. Those methods and the service behind them are responsible for finding or creating the actual data.