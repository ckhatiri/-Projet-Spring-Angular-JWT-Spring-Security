import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ChatbotService } from '../../services/chatbot.service';

interface ChatMessage {
  from: 'user' | 'bot';
  text: string;
}

@Component({
  selector: 'app-chatbot',
  imports: [CommonModule, FormsModule],
  templateUrl: './chatbot.component.html'
})
export class ChatbotComponent {
  messages: ChatMessage[] = [
    { from: 'bot', text: "Bonjour, je suis l'assistant virtuel de Bank App. Posez-moi vos questions sur les frais, plafonds, taux ou conditions bancaires." }
  ];
  question = '';
  loading = false;

  constructor(private chatbotService: ChatbotService) {}

  send(): void {
    const question = this.question.trim();
    if (!question) {
      return;
    }
    this.messages.push({ from: 'user', text: question });
    this.question = '';
    this.loading = true;

    this.chatbotService.ask(question).subscribe({
      next: (res) => {
        this.messages.push({ from: 'bot', text: res.answer });
        this.loading = false;
      },
      error: () => {
        this.messages.push({ from: 'bot', text: 'Une erreur est survenue, veuillez réessayer.' });
        this.loading = false;
      }
    });
  }
}
