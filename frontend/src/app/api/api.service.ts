import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  ChatAnswer,
  EmbeddingSummary,
  GeneratedImage,
  HistoryMessage,
  IngestResult,
  Match,
  RagAnswer,
  Source,
  Status,
  TestCustomer,
  TestDataPlan,
  ToolAnswer,
  UseCase,
} from './models';

/** Single place where the Angular UI talks to the Spring Boot API. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  status(): Observable<Status> {
    return this.http.get<Status>('/api/status');
  }

  useCases(): Observable<UseCase[]> {
    return this.http.get<UseCase[]>('/api/use-cases');
  }

  chat(message: string, temperature: number): Observable<ChatAnswer> {
    return this.http.post<ChatAnswer>('/api/chat', { message, temperature });
  }

  template(
    topic: string,
    audience: string,
    language: string,
    sentences: number,
  ): Observable<ChatAnswer> {
    return this.http.post<ChatAnswer>('/api/chat/template', {
      topic,
      audience,
      language,
      sentences,
    });
  }

  memoryChat(conversationId: string, message: string): Observable<ChatAnswer> {
    return this.http.post<ChatAnswer>('/api/chat/memory', { conversationId, message });
  }

  memoryHistory(conversationId: string): Observable<HistoryMessage[]> {
    return this.http.get<HistoryMessage[]>('/api/chat/memory', { params: { conversationId } });
  }

  clearMemory(conversationId: string): Observable<void> {
    return this.http.delete<void>('/api/chat/memory', { params: { conversationId } });
  }

  structuredPlan(domain: string): Observable<TestDataPlan> {
    return this.http.post<TestDataPlan>('/api/structured/entity', { domain });
  }

  structuredCustomers(count: number, country: string): Observable<TestCustomer[]> {
    return this.http.post<TestCustomer[]>('/api/structured/list', { count, country });
  }

  embed(text: string): Observable<EmbeddingSummary> {
    return this.http.post<EmbeddingSummary>('/api/embeddings', { text });
  }

  similarity(query: string, candidates: string[]): Observable<Match[]> {
    return this.http.post<Match[]>('/api/embeddings/similarity', { query, candidates });
  }

  askWithTools(question: string): Observable<ToolAnswer> {
    return this.http.post<ToolAnswer>('/api/tools', { question });
  }

  generateImage(prompt: string, size: string): Observable<GeneratedImage> {
    return this.http.post<GeneratedImage>('/api/images', { prompt, size });
  }

  ingest(content: string, source: string, format: string): Observable<IngestResult> {
    return this.http.post<IngestResult>('/api/rag/documents', { content, source, format });
  }

  uploadDocument(file: File): Observable<IngestResult> {
    const form = new FormData();
    form.append('file', file);
    return this.http.post<IngestResult>('/api/rag/documents/upload', form);
  }

  ragQuery(
    question: string,
    topK: number,
    similarityThreshold: number,
    advanced: boolean,
  ): Observable<RagAnswer> {
    return this.http.post<RagAnswer>('/api/rag/query', {
      question,
      topK,
      similarityThreshold,
      advanced,
    });
  }

  vectorSearch(query: string, topK: number): Observable<Source[]> {
    return this.http.get<Source[]>('/api/rag/search', { params: { query, topK } });
  }

  /**
   * Server-sent events cannot be consumed with EventSource here because the endpoint is a POST,
   * so the response body is read incrementally with fetch.
   */
  async streamChat(message: string, onToken: (token: string) => void): Promise<void> {
    const response = await fetch('/api/chat/stream', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Accept: 'text/event-stream' },
      body: JSON.stringify({ message }),
    });
    if (!response.ok || !response.body) {
      throw new Error(`Streaming failed with status ${response.status}`);
    }
    const reader = response.body.getReader();
    const decoder = new TextDecoder();
    let buffer = '';
    for (;;) {
      const { done, value } = await reader.read();
      if (done) {
        break;
      }
      buffer += decoder.decode(value, { stream: true });
      const lines = buffer.split('\n');
      buffer = lines.pop() ?? '';
      for (const line of lines) {
        if (line.startsWith('data:')) {
          onToken(line.slice('data:'.length));
        }
      }
    }
  }
}
