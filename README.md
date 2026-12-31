# Book Catalog GraphQL Service

A Spring Boot application that demonstrates GraphQL queries and mutations, validated inputs, Spring Data JPA, pagination, and batched relationship loading.

## Run the application

```bash
./mvnw spring-boot:run
```

Open GraphiQL at [http://localhost:8080/graphiql](http://localhost:8080/graphiql). The GraphQL HTTP endpoint is `http://localhost:8080/graphql`.

The app uses an H2 file database at `./data/bookcatalog`. The first startup inserts two sample books. The data directory is local to the project and persists between restarts.

## Query books

`books` returns a page. Pages are zero-based, and `size` must be from 1 to 100.

```graphql
query {
  books(page: 0, size: 10) {
    content {
      id
      title
      publishedYear
      author {
        id
        name
      }
    }
    page
    size
    totalElements
    totalPages
  }
}
```

Fetch a single book by ID:

```graphql
query {
  bookById(id: "1") {
    title
    author { name }
  }
}
```

Fetch authors and their books:

```graphql
query {
  authors {
    name
    books {
      title
      publishedYear
    }
  }
}
```

The `Author.books` field is resolved with `@BatchMapping`, which loads books for the selected authors together.

## Add a book

```graphql
mutation {
  addBook(input: {
    title: "A Wizard of Earthsea"
    authorName: "Ursula K. Le Guin"
    publishedYear: 1968
  }) {
    id
    title
    author { name }
  }
}
```

The input requires a nonblank title and author name. Titles are limited to 200 characters, author names to 120 characters, and published years to 0–2100. An existing author is reused by case-insensitive name; otherwise, the mutation creates the author.

## Persistence and schema

`Book` and `Author` are JPA entities stored in H2. The GraphQL schema is in `src/main/resources/graphql/schema.graphqls`. Hibernate updates the local schema at startup.
