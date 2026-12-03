import { Injectable } from '@angular/core';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { Subject } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class WebsocketService {
  private stompClient!: Client;
  public gameEvents$ = new Subject<any>();

  connect(gameCode: string): void {
    this.stompClient = new Client({
      webSocketFactory: () => new SockJS('http://localhost:8080/ws-bingo'),
      reconnectDelay: 3000,
      onConnect: () => {
        this.stompClient.subscribe(`/topic/game/${gameCode}`, (message) => {
          this.gameEvents$.next(JSON.parse(message.body));
        });
      }
    });
    this.stompClient.activate();
  }

  disconnect(): void {
    if (this.stompClient) {
      this.stompClient.deactivate();
    }
  }
}
