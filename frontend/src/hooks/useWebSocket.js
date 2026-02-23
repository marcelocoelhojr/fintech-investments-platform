import { useEffect, useRef } from 'react';
import { Client } from '@stomp/stompjs';

const WS_URL = (import.meta.env.VITE_API_URL || 'http://localhost:8080')
  .replace(/^http/, 'ws') + '/ws/websocket';

export function useWebSocket(onMessage) {
  const callbackRef = useRef(onMessage);
  callbackRef.current = onMessage;

  useEffect(() => {
    if (!callbackRef.current) return;

    const client = new Client({
      brokerURL: WS_URL,
      reconnectDelay: 5000,
      onConnect: () => {
        console.log('WebSocket conectado');
        client.subscribe('/topic/prices', (message) => {
          const body = JSON.parse(message.body);
          console.log('Atualização de preços recebida:', body);
          if (callbackRef.current) {
            callbackRef.current(body);
          }
        });
      },
      onStompError: (frame) => {
        console.error('WebSocket STOMP error:', frame.headers['message']);
      },
    });

    client.activate();

    return () => {
      client.deactivate();
    };
  }, []);
}
