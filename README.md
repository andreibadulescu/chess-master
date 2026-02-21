# Programare orientată pe obiecte — Tema 2

Soluție realizată de Andrei-Marcel Bădulescu, Universitatea Politehnica București <br>
Dată — 14 ianuarie 2026

### Prefață

<p> Soluția propusă respectă toate restricțiile și precizările privind design pattern-urile menționate
în cerință, mai exact implementarea corectă în aplicație a design-urilor Singleton, Factory, Strategy
și Observer. Aplicația este formată din mai multe frame-uri care sunt alcătuite într-o abordare top-down,
ceea ce ușurează depanarea sau schimbarea aspectului sau funcționalității interfeței.</p>

### Implementarea soluției
#### Design Patterns
<p> Codul jocului a fost rescris astfel încât să respecte design pattern-uri aplicabile în lumea reală,
permițând un control mai ușor asupra funcționalităților implementate, depanarea mai rapidă, dar și 
o implementare simplificată a altor clase pe viitor. În cazul pattern-ului Observer, acesta ne ajută să
notificăm în egală măsură diverse obiecte ce depind de actualizările anumitor date sau anumitor frame-uri
subalterne. </p>

#### Interfață
<p> Interfața este structurată în patru meniuri mari: ecranul de autentificare, unde utilizatorul trebuie
să introducă e-mail-ul și parola unui cont. Sunt oferite condițiile minime pentru parolă, iar în cazul
unei erori din cauza credențialelor greșite este afișat un dialog specific problemei întâmpinate.

Meniul principal afișează numele utilizatorului, punctele acumulate până în momentul respectiv,
jocurile care au rămas deschise, cât și două butoane ce permit pornirea unui joc nou sau preluarea
unuia salvat anterior. Dacă utilizatorul vrea să reia un joc deja început, acesta are opțiunea de a
alege dintr-o listă ce descrie fiecare joc (câte piese a capturat și numărul de puncte acumulat până
în acel punct. 

Odată ce jocul efectiv începe, este afișată tabla de șah, alături de piesele capturate de calculator
și de jucător, numărul de puncte acumulat de fiecare în decursul meciului, culoarea fiecărui jucător,
cât și tabla cu tot cu marcaje pentru coloane și rânduri. Jucătorul poate selecta oricare dintre piesele
lui pentru a vedea mutările posibile, iar mai apoi ori să deselecteze piesa ori să confirme prin apăsare
o mutare din cele afișate.

La finalul meciului, este afișat un rezumat cu modul în care s-a terminat meciul, balanța punctelor pentru ambii jucători, noul total de
puncte al jucătorului autentificat, cât și un buton care duce la închiderea bilanțului.

</p>


<b> Copyright 2026 © Andrei-Marcel Bădulescu. All rights reserved. </b>