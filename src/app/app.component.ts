import { Component, OnDestroy, ViewChild } from '@angular/core';
import { BingoApiService } from './services/bingo-api.service';
import { WebsocketService } from './services/websocket.service';
import { BingoBoardComponent } from './components/bingo-board/bingo-board.component';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnDestroy {
  @ViewChild(BingoBoardComponent) board!: BingoBoardComponent;

  playerName = '';
  playerEmail = '';
  isLoggedIn = false;

  playerWins = 0;
  playerGamesPlayed = 0;
  connectedTimeFormatted = '0s';
  leaderboard: any[] = [];

  gameMode = 'AI_NORMAL';
  joinCode = '';
  inGame = false;
  isHost = false;
  gameCode = '';

  // Espace Administrateur
  showAdminPanel = false;
  isAdminAuthenticated = false;
  adminUser = '';
  adminPass = '';
  adminData: any = null;

  private heartbeatTimer: any;
  private adminRefreshTimer: any;

  constructor(private api: BingoApiService, private ws: WebsocketService) {}

  login(): void {
    if (!this.playerName || !this.playerEmail) return;
    this.api.registerPlayer(this.playerName, this.playerEmail).subscribe({
      next: (player) => {
        this.isLoggedIn = true;
        this.playerWins = player.wins || 0;
        this.playerGamesPlayed = player.gamesPlayed || 0;
        this.refreshStats();
        this.startHeartbeat();
      },
      error: (err) => alert(err.error?.error || 'Erreur de connexion au serveur')
    });
  }

  private startHeartbeat(): void {
    this.stopHeartbeat();
    this.heartbeatTimer = setInterval(() => {
      if (this.isLoggedIn && this.playerEmail) {
        this.api.sendHeartbeat(this.playerEmail).subscribe({
          next: (res) => {
            if (res && res.totalConnectedFormatted) {
              this.connectedTimeFormatted = res.totalConnectedFormatted;
            }
          }
        });
      }
    }, 10000);
  }

  private stopHeartbeat(): void {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer);
      this.heartbeatTimer = null;
    }
  }

  refreshStats(): void {
    if (!this.playerEmail) return;
    this.api.getPlayerStats(this.playerEmail).subscribe({
      next: (player) => {
        this.playerWins = player.wins || 0;
        this.playerGamesPlayed = player.gamesPlayed || 0;
      }
    });
    this.api.getLeaderboard().subscribe({
      next: (list) => (this.leaderboard = list)
    });
  }

  createGame(): void {
    this.api.createGame(this.playerEmail, this.playerName, this.gameMode).subscribe({
      next: (session) => this.enterRoom(session, true),
      error: (err) => alert(err.error?.error || 'Erreur création partie')
    });
  }

  joinGame(): void {
    if (!this.joinCode) return;
    this.api.joinGame(this.joinCode.toUpperCase(), this.playerEmail, this.playerName).subscribe({
      next: (session) => this.enterRoom(session, false),
      error: (err) => alert(err.error?.error || 'Code de salle invalide')
    });
  }

  private enterRoom(session: any, host: boolean): void {
    this.inGame = true;
    this.isHost = host;
    this.gameCode = session.gameCode;
    this.ws.connect(session.gameCode);

    setTimeout(() => {
      this.board.gameCode = session.gameCode;
      this.board.playerEmail = this.playerEmail;
      this.board.playerName = this.playerName;
      this.board.isHost = host;
      this.board.card = session.playerCards[this.playerEmail];
      this.board.marked = session.markedCells[this.playerEmail];
      this.board.playersInRoom = Object.values(session.playerNames || {});
    });
  }

  startGame(): void {
    this.api.startGame(this.gameCode, this.playerEmail).subscribe();
  }
  resetGame(): void {
    this.ws.disconnect();
    if (this.board) {
      this.board.drawnNumbers = [];
      this.board.lastDrawn = null;
      this.board.statusMessage = 'Nouvelle partie prête ! Cliquez sur Démarrer.';
    }
    this.api.createGame(this.playerEmail, this.playerName, this.gameMode).subscribe({
      next: (session) => this.enterRoom(session, true),
      error: (err) => alert(err.error?.error || 'Erreur lors de la réinitialisation de la partie')
    });
  }

  logout(): void {
    this.stopHeartbeat();
    this.ws.disconnect();
    this.inGame = false;
    this.isHost = false;
    this.gameCode = '';
    this.joinCode = '';
    this.isLoggedIn = false;
    this.playerName = '';
    this.playerEmail = '';
    this.playerWins = 0;
    this.playerGamesPlayed = 0;
    this.connectedTimeFormatted = '0s';
  }

  // --- FONCTIONS DASHBOARD ADMIN ---
  toggleAdminPanel(): void {
    this.showAdminPanel = !this.showAdminPanel;
    if (this.showAdminPanel && this.isAdminAuthenticated) {
      this.loadAdminDashboard();
      this.startAdminAutoRefresh();
    } else {
      this.stopAdminAutoRefresh();
    }
  }

  loginAdmin(): void {
    this.api.getAdminDashboard(this.adminUser, this.adminPass).subscribe({
      next: (data) => {
        this.isAdminAuthenticated = true;
        this.adminData = data;
        this.startAdminAutoRefresh();
      },
      error: () => alert('Identifiants Admin incorrects ! (Par défaut : admin / admin123)')
    });
  }

  loadAdminDashboard(): void {
    if (!this.isAdminAuthenticated) return;
    this.api.getAdminDashboard(this.adminUser, this.adminPass).subscribe({
      next: (data) => (this.adminData = data)
    });
  }

  private startAdminAutoRefresh(): void {
    this.stopAdminAutoRefresh();
    this.adminRefreshTimer = setInterval(() => {
      if (this.showAdminPanel && this.isAdminAuthenticated) {
        this.loadAdminDashboard();
      }
    }, 10000);
  }

  private stopAdminAutoRefresh(): void {
    if (this.adminRefreshTimer) {
      clearInterval(this.adminRefreshTimer);
      this.adminRefreshTimer = null;
    }
  }

  exportCsv(): void {
    this.api.downloadAdminCsv(this.adminUser, this.adminPass).subscribe((csvText) => {
      const blob = new Blob([csvText], { type: 'text/csv;charset=utf-8;' });
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = 'statistiques_bingo.csv';
      a.click();
    });
  }

  ngOnDestroy(): void {
    this.stopHeartbeat();
    this.stopAdminAutoRefresh();
  }
}
