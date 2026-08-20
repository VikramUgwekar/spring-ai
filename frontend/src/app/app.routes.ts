import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    title: 'Spring AI use cases',
    loadComponent: () => import('./pages/overview').then((m) => m.Overview),
  },
  {
    path: 'chat',
    title: 'Chat completion',
    loadComponent: () => import('./pages/chat-page').then((m) => m.ChatPage),
  },
  {
    path: 'streaming',
    title: 'Streaming',
    loadComponent: () => import('./pages/streaming-page').then((m) => m.StreamingPage),
  },
  {
    path: 'prompt-template',
    title: 'Prompt templates',
    loadComponent: () => import('./pages/prompt-template-page').then((m) => m.PromptTemplatePage),
  },
  {
    path: 'memory',
    title: 'Conversational memory',
    loadComponent: () => import('./pages/memory-page').then((m) => m.MemoryPage),
  },
  {
    path: 'structured-output',
    title: 'Structured output',
    loadComponent: () =>
      import('./pages/structured-output-page').then((m) => m.StructuredOutputPage),
  },
  {
    path: 'embeddings',
    title: 'Embeddings',
    loadComponent: () => import('./pages/embeddings-page').then((m) => m.EmbeddingsPage),
  },
  {
    path: 'tools',
    title: 'Tool calling',
    loadComponent: () => import('./pages/tools-page').then((m) => m.ToolsPage),
  },
  {
    path: 'rag',
    title: 'RAG',
    loadComponent: () => import('./pages/rag-page').then((m) => m.RagPage),
  },
  {
    path: 'image',
    title: 'Image generation',
    loadComponent: () => import('./pages/image-page').then((m) => m.ImagePage),
  },
  { path: '**', redirectTo: '' },
];
