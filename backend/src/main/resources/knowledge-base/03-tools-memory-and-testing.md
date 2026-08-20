# Tools, memory, structured output and testing

## Tool calling

A tool is a Java method annotated with `@Tool`. Spring AI derives a JSON schema from the method
signature, sends it with the request, executes the method when the model asks for it and returns the
result to the model. Use `@ToolParam` to document parameters, and `returnDirect = true` when the tool
result should be returned to the user without another model round trip. Tools are how a model reads
live data or triggers an action; keep them small, side-effect aware and validate their inputs.

## Conversational memory

`ChatMemory` stores the messages of a conversation, keyed by a conversation id.
`MessageWindowChatMemory` keeps a sliding window of the last N messages, backed by a
`ChatMemoryRepository` (in-memory, JDBC, Cassandra or Neo4j). `MessageChatMemoryAdvisor` adds the
stored messages to every request, so the model can resolve follow-up questions.

## Structured output

`call().entity(MyRecord.class)` appends the JSON schema of the target type to the prompt and
deserializes the response into that type. `BeanOutputConverter`, `ListOutputConverter` and
`MapOutputConverter` are the underlying converters. For generic types use a
`ParameterizedTypeReference`, for example `new ParameterizedTypeReference<List<Customer>>() {}`.
This is the most practical way to generate test data: describe the shape once as a Java record and
let the model fill in realistic values.

## Testing AI code

- Unit tests: mock `ChatModel` or `ChatClient` so no network call happens.
- Integration tests: `SimpleVectorStore` plus a small fixture corpus keeps RAG tests hermetic.
- Evaluation: `RelevancyEvaluator` and `FactCheckingEvaluator` use a model to judge whether an answer
  is relevant to the question and supported by the retrieved documents. Run them over a fixed set of
  question/answer pairs to detect regressions when a prompt or model changes.
- Prefer deterministic settings in tests: `temperature(0.0)` and a pinned model version.
