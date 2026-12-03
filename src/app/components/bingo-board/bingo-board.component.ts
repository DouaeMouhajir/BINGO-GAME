import { Component, EventEmitter, OnInit, OnDestroy, Output } from '@angular/core';
import { BingoApiService } from '../../services/bingo-api.service';
import { WebsocketService } from '../../services/websocket.service';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-bingo-board',
  templateUrl: './bingo-board.component.html',
  styleUrls: ['./bingo-board.component.css']
})
export class BingoBoardComponent implements OnInit, OnDestroy {
  @Output() bingoWon = new EventEmitter<void>();

  headers = ['B', 'I', 'N', 'G', 'O'];
  allNumbers = Array.from({ length: 75 }, (_, i) => i + 1);
  gameCode = '';
  playerEmail = '';
  playerName = '';
  isHost = false;
  soundEnabled = true;

  playersInRoom: string[] = [];
  copied = false;

  card: number[][] = [];
  marked: boolean[][] = [];
  drawnNumbers: number[] = [];
  lastDrawn: number | null = null;
  statusMessage = 'En attente du démarrage...';
  private wsSub?: Subscription;

  constructor(private api: BingoApiService, private ws: WebsocketService) {}

  ngOnInit(): void {
    this.wsSub = this.ws.gameEvents$.subscribe(event => {
      this.statusMessage = event.message;
      if (event.type === 'GAME_STARTED') {
        this.lastDrawn = null;
        this.drawnNumbers = [];
      } else if (event.type === 'NUMBER_DRAWN') {
        this.lastDrawn = event.drawnNumber;
        this.drawnNumbers = event.payload || [];
        this.playTone(580, 0.12);
      } else if (event.type === 'PLAYER_JOINED') {
        this.playersInRoom = Object.values(event.payload || {});
      } else if (event.type === 'BINGO_WINNER') {
        this.playWinFanfare();
        this.bingoWon.emit();
        alert(event.message);
      } else if (event.type === 'FALSE_BINGO') {
        this.playTone(180, 0.35);
      }
    });
  }

  formatLetter(n: number | null): string {
    if (!n) return '';
    if (n <= 15) return 'B-' + n;
    if (n <= 30) return 'I-' + n;
    if (n <= 45) return 'N-' + n;
    if (n <= 60) return 'G-' + n;
    return 'O-' + n;
  }

  isNumberDrawn(n: number): boolean {
    return this.drawnNumbers.includes(n);
  }

  onCellClick(row: number, col: number): void {
    if (this.marked[row][col]) return;
    this.api.markCell(this.gameCode, this.playerEmail, row, col).subscribe({
      next: () => {
        this.marked[row][col] = true;
        this.playTone(760, 0.08);
      },
      error: (err) => {
        this.playTone(200, 0.2);
        alert(err.error?.error || 'Numéro non encore tiré !');
      }
    });
  }

  onDeclareBingo(): void {
    this.api.declareBingo(this.gameCode, this.playerEmail).subscribe({
      next: () => this.bingoWon.emit(),
      error: (err) => alert(err.error?.error || 'Faux Bingo !')
    });
  }

  copyRoomCode(): void {
    navigator.clipboard.writeText(this.gameCode);
    this.copied = true;
    setTimeout(() => (this.copied = false), 2000);
  }

  private playTone(freq: number, duration: number): void {
    if (!this.soundEnabled) return;
    try {
      const ctx = new (window.AudioContext || (window as any).webkitAudioContext)();
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.frequency.value = freq;
      gain.gain.setValueAtTime(0.08, ctx.currentTime);
      gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + duration);
      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start();
      osc.stop(ctx.currentTime + duration);
    } catch {}
  }

  private playWinFanfare(): void {
    [523, 659, 784, 1046].forEach((f, idx) => {
      setTimeout(() => this.playTone(f, 0.22), idx * 120);
    });
  }

  ngOnDestroy(): void {
    this.wsSub?.unsubscribe();
    this.ws.disconnect();
  }
}
