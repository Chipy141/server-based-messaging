// server.js
const express = require('express');
const http = require('http');
const socketIo = require('socket.io');
const path = require('path');

const app = express();
const server = http.createServer(app);
const io = socketIo(server, {
cors: {
origin: "*", // Allow all origins for demo purposes
methods: ["GET", "POST"]
}
});

// Track active rooms: { roomName: Set(socketIds) }
const rooms = {};

io.on('connection', (socket) => {
console.log('New client connected:', socket.id);

// Create a room
socket.on('createRoom', (roomName) => {
socket.join(roomName);
rooms[roomName] = rooms[roomName] || new Set();
rooms[roomName].add(socket.id);
io.emit('roomListUpdate', Object.keys(rooms));
console.log(`Room created: ${roomName}`);
});

// Join a room
socket.on('joinRoom', (roomName) => {
socket.join(roomName);
rooms[roomName] = rooms[roomName] || new Set();
rooms[roomName].add(socket.id);
io.emit('roomListUpdate', Object.keys(rooms));
console.log(`Client joined room: ${roomName}`);
});

// Relay WebRTC signals (offer, answer, ICE)
socket.on('signal', ({ roomName, to, signal }) => {
io.to(to).emit('signal', { from: socket.id, signal });
});

// Handle disconnection
socket.on('disconnect', () => {
console.log('Client disconnected:', socket.id);
// Remove socket from all rooms
for (const room in rooms) {
rooms[room].delete(socket.id);
if (rooms[room].size === 0) {
delete rooms[room];
io.emit('roomListUpdate', Object.keys(rooms));
}
}
});
});

// Serve static HTML file
app.use(express.static(path.join(__dirname, 'public')));

const PORT = process.env.PORT || 3000;
server.listen(PORT, () => {
console.log(`Server running on port ${PORT}`);
});
