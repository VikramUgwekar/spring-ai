export interface UseCase {
  id: string;
  title: string;
  description: string;
  endpoint: string;
  snippet: string;
}

export interface Status {
  configured: boolean;
  baseUrl: string;
  chatModel: string;
  embeddingModel: string;
}

export interface ChatAnswer {
  answer: string;
  model: string | null;
  totalTokens: number | null;
}

export interface HistoryMessage {
  role: string;
  text: string;
}

export interface TestDataPlan {
  domain: string;
  entities: string[];
  edgeCases: string[];
  notes: string;
}

export interface TestCustomer {
  name: string;
  email: string;
  country: string;
  age: number;
  active: boolean;
}

export interface EmbeddingSummary {
  dimensions: number;
  preview: number[];
}

export interface Match {
  text: string;
  score: number;
}

export interface ToolAnswer {
  answer: string;
  knownOrderIds: string[];
}

export interface GeneratedImage {
  url: string | null;
  b64Json: string | null;
}

export interface IngestResult {
  chunks: number;
}

export interface Source {
  source: string;
  score: number | null;
  excerpt: string;
}

export interface RagAnswer {
  answer: string;
  sources: Source[];
}
