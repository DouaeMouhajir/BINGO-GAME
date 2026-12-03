import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class BingoApiService {
  private baseUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  registerPlayer(name: string, email: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/players/register`, { name, email });
  }

  sendHeartbeat(email: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/players/${email}/heartbeat`, {});
  }

  getPlayerStats(email: string): Observable<any> {
    return this.http.get(`${this.baseUrl}/players/${email}/stats`);
  }

  getLeaderboard(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/players/leaderboard`);
  }

  createGame(hostEmail: string, hostName: string, mode: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/games/create`, { hostEmail, hostName, mode });
  }

  joinGame(gameCode: string, playerEmail: string, playerName: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/games/join`, { gameCode, playerEmail, playerName });
  }

  startGame(gameCode: string, hostEmail: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/games/${gameCode}/start?hostEmail=${hostEmail}`, {});
  }

  markCell(gameCode: string, playerEmail: string, row: number, col: number): Observable<any> {
    return this.http.post(`${this.baseUrl}/games/mark`, { gameCode, playerEmail, row, col });
  }

  declareBingo(gameCode: string, playerEmail: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/games/${gameCode}/bingo?playerEmail=${playerEmail}`, {});
  }

  getAdminDashboard(username: string, password: string): Observable<any> {
    const headers = new HttpHeaders({
      Authorization: 'Basic ' + btoa(`${username}:${password}`)
    });
    return this.http.get(`${this.baseUrl}/admin/dashboard`, { headers });
  }

  downloadAdminCsv(username: string, password: string): Observable<string> {
    const headers = new HttpHeaders({
      Authorization: 'Basic ' + btoa(`${username}:${password}`)
    });
    return this.http.get(`${this.baseUrl}/admin/export/csv`, { headers, responseType: 'text' });
  }
}
