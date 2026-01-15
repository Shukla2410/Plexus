/**
 * Plexus - Main JavaScript Application
 * Handles WebSocket connections, authentication, and chat functionality
 */

// =========================== CONFIGURATION ===========================

const CONFIG = {
    serverUrl: 'http://localhost:8080',
    wsEndpoint: '/ws',
    reconnectDelay: 3000,
    maxReconnectAttempts: 5,
    typingTimeout: 2000
};

// =========================== STATE ===========================

const state = {
    stompClient: null,
    connected: false,
    currentUser: null,
    userColor: null,
    authToken: null,         // JWT token for authentication
    isLogin: true,           // true = login mode, false = register mode
    typingUsers: new Set(),
    typingTimer: null,
    isTyping: false,
    reconnectAttempts: 0,
    emojiPicker: null,
    // Room state
    currentRoomId: null,
    currentRoomName: null,
    isSecretRoom: false
};

// =========================== DOM ELEMENTS ===========================

const elements = {
    // Pages
    landingPage: document.getElementById('landingPage'),
    loginPage: document.getElementById('loginPage'),
    lobbyPage: document.getElementById('lobbyPage'),
    chatPage: document.getElementById('chatPage'),

    // Auth
    authForm: document.getElementById('authForm'),
    loginTab: document.getElementById('loginTab'),
    registerTab: document.getElementById('registerTab'),
    username: document.getElementById('username'),
    password: document.getElementById('password'),
    authError: document.getElementById('authError'),
    authButton: document.getElementById('authButton'),
    authButtonText: document.getElementById('authButtonText'),
    authSpinner: document.getElementById('authSpinner'),
    serverStatus: document.getElementById('serverStatus'),

    // Lobby
    lobbyUsername: document.getElementById('lobbyUsername'),
    roomName: document.getElementById('roomName'),
    joinRoomId: document.getElementById('joinRoomId'),
    joinRoomError: document.getElementById('joinRoomError'),
    roomList: document.getElementById('roomList'),
    secretRoomInfo: document.getElementById('secretRoomInfo'),
    secretRoomId: document.getElementById('secretRoomId'),

    // Chat
    messagesContainer: document.getElementById('messagesContainer'),
    messageForm: document.getElementById('messageForm'),
    messageInput: document.getElementById('messageInput'),
    sendButton: document.getElementById('sendButton'),
    emojiButton: document.getElementById('emojiButton'),
    typingIndicator: document.getElementById('typingIndicator'),
    connectionStatus: document.getElementById('connectionStatus'),
    chatRoomTitle: document.getElementById('chatRoomTitle'),
    sidebarRoomName: document.getElementById('sidebarRoomName'),

    // Sidebar
    sidebar: document.getElementById('sidebar'),
    sidebarOverlay: document.getElementById('sidebarOverlay'),
    userList: document.getElementById('userList'),
    onlineCount: document.getElementById('onlineCount'),
    currentUsername: document.getElementById('currentUsername'),
    currentUserAvatar: document.getElementById('currentUserAvatar'),

    // Audio
    notificationSound: document.getElementById('notificationSound')
};

// =========================== INITIALIZATION ===========================

document.addEventListener('DOMContentLoaded', () => {
    checkServerStatus();
    setupEventListeners();
    setupEmojiPicker();
    setupTextareaAutoResize();

    // Check for existing session
    const token = localStorage.getItem('plexus_token');
    if (token) {
        state.authToken = token;
        state.currentUser = localStorage.getItem('plexus_username');
        state.userColor = localStorage.getItem('plexus_color');
        showLobbyPage();
    } else {
        showLandingPage();
    }
});

/**
 * Check if the server is reachable
 */
async function checkServerStatus() {
    try {
        const response = await fetch(`${CONFIG.serverUrl}/api/auth/check/test`, {
            method: 'GET',
            mode: 'cors'
        });

        if (response.ok) {
            updateServerStatus(true);
        } else {
            updateServerStatus(false);
        }
    } catch (error) {
        console.error('Server check failed:', error);
        updateServerStatus(false);
    }
}

/**
 * Update server status indicator
 */
function updateServerStatus(online) {
    if (online) {
        elements.serverStatus.innerHTML = `
            <span class="w-2 h-2 bg-green-500 rounded-full mr-2"></span>
            Server online
        `;
        elements.serverStatus.classList.remove('text-red-400');
        elements.serverStatus.classList.add('text-green-400');
    } else {
        elements.serverStatus.innerHTML = `
            <span class="w-2 h-2 bg-red-500 rounded-full mr-2 animate-pulse"></span>
            Server offline - Start the Java server
        `;
        elements.serverStatus.classList.remove('text-green-400');
        elements.serverStatus.classList.add('text-red-400');
    }
}

/**
 * Setup all event listeners
 */
function setupEventListeners() {
    // Message input events
    elements.messageInput.addEventListener('keydown', handleMessageKeydown);
    elements.messageInput.addEventListener('input', handleTyping);

    // Window events
    window.addEventListener('beforeunload', disconnect);
}

/**
 * Setup emoji picker using emoji-picker-element
 */
function setupEmojiPicker() {
    // Create a simple emoji picker dropdown
    const commonEmojis = ['😀', '😂', '😍', '🥰', '😎', '🤔', '👍', '👎', '❤️', '🎉',
        '🔥', '✨', '💯', '🙌', '👏', '😊', '😢', '😤', '🤣', '😘',
        '🥳', '😴', '🤗', '😈', '👀', '💪', '🤝', '✅', '❌', '⭐'];

    const pickerContainer = document.createElement('div');
    pickerContainer.id = 'emojiPickerContainer';
    pickerContainer.className = 'hidden absolute bottom-full right-0 mb-2 p-3 bg-dark-100 border border-white/10 rounded-xl shadow-2xl z-50';
    pickerContainer.style.width = '280px';

    let emojiGrid = '<div class="grid grid-cols-6 gap-2">';
    commonEmojis.forEach(emoji => {
        emojiGrid += `<button type="button" class="text-xl p-2 hover:bg-white/10 rounded-lg transition-all" onclick="insertEmoji('${emoji}')">${emoji}</button>`;
    });
    emojiGrid += '</div>';

    pickerContainer.innerHTML = emojiGrid;
    elements.messageInput.parentElement.appendChild(pickerContainer);

    // Toggle emoji picker
    elements.emojiButton.addEventListener('click', () => {
        pickerContainer.classList.toggle('hidden');
    });

    // Close picker when clicking outside
    document.addEventListener('click', (e) => {
        if (!elements.emojiButton.contains(e.target) && !pickerContainer.contains(e.target)) {
            pickerContainer.classList.add('hidden');
        }
    });
}

/**
 * Insert emoji into message input
 */
function insertEmoji(emoji) {
    const input = elements.messageInput;
    const start = input.selectionStart;
    const end = input.selectionEnd;
    const text = input.value;

    input.value = text.substring(0, start) + emoji + text.substring(end);
    input.selectionStart = input.selectionEnd = start + emoji.length;
    input.focus();

    // Hide picker
    document.getElementById('emojiPickerContainer').classList.add('hidden');
}

/**
 * Setup textarea auto-resize
 */
function setupTextareaAutoResize() {
    elements.messageInput.addEventListener('input', function () {
        this.style.height = 'auto';
        this.style.height = Math.min(this.scrollHeight, 150) + 'px';
    });
}

// =========================== AUTHENTICATION ===========================

/**
 * Switch to login mode
 */
function switchToLogin() {
    state.isLogin = true;
    elements.loginTab.classList.add('bg-primary-600', 'text-white');
    elements.loginTab.classList.remove('text-gray-400');
    elements.registerTab.classList.remove('bg-primary-600', 'text-white');
    elements.registerTab.classList.add('text-gray-400');
    elements.authButtonText.textContent = 'Login';
    hideAuthError();
}

/**
 * Switch to register mode
 */
function switchToRegister() {
    state.isLogin = false;
    elements.registerTab.classList.add('bg-primary-600', 'text-white');
    elements.registerTab.classList.remove('text-gray-400');
    elements.loginTab.classList.remove('bg-primary-600', 'text-white');
    elements.loginTab.classList.add('text-gray-400');
    elements.authButtonText.textContent = 'Create Account';
    hideAuthError();
}

/**
 * Handle authentication form submission
 */
async function handleAuth(event) {
    event.preventDefault();

    const username = elements.username.value.trim();
    const password = elements.password.value;

    // Validate input
    if (!username || !password) {
        showAuthError('Please fill in all fields');
        return;
    }

    if (username.length < 3) {
        showAuthError('Username must be at least 3 characters');
        return;
    }

    if (password.length < 4) {
        showAuthError('Password must be at least 4 characters');
        return;
    }

    // Show loading state
    setAuthLoading(true);

    try {
        const endpoint = state.isLogin ? '/api/auth/login' : '/api/auth/register';
        const response = await fetch(`${CONFIG.serverUrl}${endpoint}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ username, password })
        });

        const data = await response.json();

        if (data.success) {
            state.currentUser = data.username;
            state.userColor = data.color;
            state.authToken = data.token;

            // Store session
            localStorage.setItem('plexus_token', data.token);
            localStorage.setItem('plexus_username', data.username);
            localStorage.setItem('plexus_color', data.color);

            // Show lobby page instead of connecting directly
            showLobbyPage();
        } else {
            showAuthError(data.message || 'Authentication failed');
        }
    } catch (error) {
        console.error('Auth error:', error);
        showAuthError('Cannot connect to server. Please ensure the server is running.');
    } finally {
        setAuthLoading(false);
    }
}

/**
 * Show authentication error message
 */
function showAuthError(message) {
    elements.authError.textContent = message;
    elements.authError.classList.remove('hidden');
}

/**
 * Hide authentication error message
 */
function hideAuthError() {
    elements.authError.classList.add('hidden');
}

/**
 * Set authentication loading state
 */
function setAuthLoading(loading) {
    elements.authButton.disabled = loading;
    elements.authButtonText.classList.toggle('hidden', loading);
    elements.authSpinner.classList.toggle('hidden', !loading);
}

// =========================== WEBSOCKET CONNECTION ===========================

/**
 * Connect to WebSocket server
 */
function connectWebSocket() {
    const socket = new SockJS(`${CONFIG.serverUrl}${CONFIG.wsEndpoint}`);
    state.stompClient = Stomp.over(socket);

    // Disable console logging for STOMP
    state.stompClient.debug = () => { };

    state.stompClient.connect({}, onConnected, onConnectionError);
}

/**
 * Handle successful WebSocket connection
 */
function onConnected() {
    state.connected = true;
    state.reconnectAttempts = 0;

    // Subscribe to room-specific topic
    state.stompClient.subscribe(`/topic/room.${state.currentRoomId}`, onMessageReceived);

    // Subscribe to private messages (user-specific topic)
    state.stompClient.subscribe(`/topic/private.${state.currentUser.toLowerCase()}`, onPrivateMessageReceived);

    // Subscribe to room typing indicator
    state.stompClient.subscribe(`/topic/room.${state.currentRoomId}.typing`, onTypingReceived);

    // Subscribe to room members updates
    state.stompClient.subscribe(`/topic/room.${state.currentRoomId}.members`, onUsersUpdated);

    // Subscribe to online users updates (global)
    state.stompClient.subscribe('/topic/users', onUsersUpdated);

    // Subscribe to message history (for loading previous messages)
    state.stompClient.subscribe(`/topic/room.${state.currentRoomId}.history`, onMessageReceived);

    // Send room join message
    const joinMessage = {
        sender: state.currentUser,
        roomId: state.currentRoomId,
        type: 'JOIN'
    };
    state.stompClient.send('/app/chat.room.join', {}, JSON.stringify(joinMessage));

    // Switch to chat page
    showChatPage();

    // Update connection status
    updateConnectionStatus(true);
}

/**
 * Handle WebSocket connection error
 */
function onConnectionError(error) {
    console.error('WebSocket connection error:', error);
    state.connected = false;
    updateConnectionStatus(false);

    // Attempt reconnection
    if (state.reconnectAttempts < CONFIG.maxReconnectAttempts) {
        state.reconnectAttempts++;
        console.log(`Reconnecting... Attempt ${state.reconnectAttempts}`);
        setTimeout(connectWebSocket, CONFIG.reconnectDelay);
    } else {
        showAuthError('Connection lost. Please refresh the page.');
        showLoginPage();
    }
}

/**
 * Disconnect from WebSocket server
 */
function disconnect() {
    if (state.stompClient && state.connected) {
        state.stompClient.disconnect();
        state.connected = false;
    }
}

/**
 * Update connection status indicator
 */
function updateConnectionStatus(connected) {
    if (connected) {
        elements.connectionStatus.innerHTML = `
            <span class="w-2 h-2 bg-green-500 rounded-full"></span>
            <span class="text-gray-400">Connected</span>
        `;
    } else {
        elements.connectionStatus.innerHTML = `
            <span class="w-2 h-2 bg-red-500 rounded-full animate-pulse"></span>
            <span class="text-red-400">Disconnected</span>
        `;
    }
}

// =========================== MESSAGE HANDLING ===========================

/**
 * Send a chat message
 */
function sendMessage(event) {
    event.preventDefault();

    const content = elements.messageInput.value.trim();

    if (!content || !state.connected) {
        return;
    }

    const chatMessage = {
        sender: state.currentUser,
        content: content,
        roomId: state.currentRoomId,
        type: 'CHAT'
    };

    state.stompClient.send('/app/chat.send', {}, JSON.stringify(chatMessage));

    // Clear input
    elements.messageInput.value = '';
    elements.messageInput.style.height = 'auto';

    // Stop typing indicator
    stopTyping();
}

/**
 * Handle received public message
 */
function onMessageReceived(payload) {
    const message = JSON.parse(payload.body);
    displayMessage(message);
}

/**
 * Handle received private message
 */
function onPrivateMessageReceived(payload) {
    const message = JSON.parse(payload.body);
    displayMessage(message, true);

    // Play notification sound for incoming private messages
    if (message.sender !== state.currentUser) {
        playNotificationSound();
    }
}

/**
 * Display a message in the chat
 */
function displayMessage(message, isPrivate = false) {
    const messageElement = document.createElement('div');

    // Handle different message types
    switch (message.type) {
        case 'JOIN':
        case 'LEAVE':
            messageElement.className = 'message-join-leave flex items-center justify-center gap-2';
            const icon = message.type === 'JOIN' ? '→' : '←';
            const color = message.type === 'JOIN' ? 'text-green-400' : 'text-red-400';
            messageElement.innerHTML = `
                <span class="${color}">${icon}</span>
                <span>${escapeHtml(message.content)}</span>
            `;
            break;

        case 'SYSTEM':
            messageElement.className = 'message-system message-bubble px-4 py-3 rounded-xl max-w-[80%] mx-auto text-center';
            messageElement.innerHTML = `
                <span class="text-teal-300">${escapeHtml(message.content)}</span>
            `;
            break;

        case 'PRIVATE':
            const isOwnPM = message.sender === state.currentUser;
            messageElement.className = `flex ${isOwnPM ? 'justify-end' : 'justify-start'} animate-slide-up`;
            messageElement.innerHTML = createPrivateMessageHTML(message, isOwnPM);
            break;

        default: // CHAT
            const isOwn = message.sender === state.currentUser;
            messageElement.className = `flex ${isOwn ? 'justify-end' : 'justify-start'} animate-slide-up`;
            messageElement.innerHTML = createChatMessageHTML(message, isOwn);
    }

    elements.messagesContainer.appendChild(messageElement);
    scrollToBottom();
}

/**
 * Create HTML for a regular chat message
 */
function createChatMessageHTML(message, isOwn) {
    const time = formatTime(message.timestamp);
    const senderColor = message.senderColor || '#94a3b8';

    if (isOwn) {
        return `
            <div class="message-bubble message-own px-4 py-3 rounded-2xl rounded-br-md max-w-[70%] shadow-lg">
                <p class="text-white break-words">${escapeHtml(message.content)}</p>
                <p class="text-xs text-white/60 mt-1 text-right">${time}</p>
            </div>
        `;
    } else {
        return `
            <div class="flex items-end gap-2 max-w-[70%]">
                <div class="w-8 h-8 rounded-lg flex-shrink-0 flex items-center justify-center text-white text-sm font-semibold" style="background: ${senderColor}">
                    ${message.sender.charAt(0).toUpperCase()}
                </div>
                <div class="message-bubble message-other px-4 py-3 rounded-2xl rounded-bl-md">
                    <p class="text-xs font-medium mb-1" style="color: ${senderColor}">${escapeHtml(message.sender)}</p>
                    <p class="text-white break-words">${escapeHtml(message.content)}</p>
                    <p class="text-xs text-gray-500 mt-1">${time}</p>
                </div>
            </div>
        `;
    }
}

/**
 * Create HTML for a private message
 */
function createPrivateMessageHTML(message, isOwn) {
    const time = formatTime(message.timestamp);
    const senderColor = message.senderColor || '#a78bfa';
    const recipient = isOwn ? message.recipient : message.sender;
    const label = isOwn ? `To: ${message.recipient}` : `From: ${message.sender}`;

    if (isOwn) {
        return `
            <div class="message-bubble message-private px-4 py-3 rounded-2xl rounded-br-md max-w-[70%] shadow-lg">
                <div class="flex items-center gap-2 mb-1">
                    <span class="pm-indicator">Private</span>
                    <span class="text-xs text-violet-300">${label}</span>
                </div>
                <p class="text-white break-words">${escapeHtml(message.content)}</p>
                <p class="text-xs text-white/60 mt-1 text-right">${time}</p>
            </div>
        `;
    } else {
        return `
            <div class="flex items-end gap-2 max-w-[70%]">
                <div class="w-8 h-8 rounded-lg flex-shrink-0 flex items-center justify-center text-white text-sm font-semibold bg-violet-600">
                    ${message.sender.charAt(0).toUpperCase()}
                </div>
                <div class="message-bubble message-private px-4 py-3 rounded-2xl rounded-bl-md">
                    <div class="flex items-center gap-2 mb-1">
                        <span class="pm-indicator">Private</span>
                        <span class="text-xs text-violet-300">${label}</span>
                    </div>
                    <p class="text-white break-words">${escapeHtml(message.content)}</p>
                    <p class="text-xs text-violet-300/60 mt-1">${time}</p>
                </div>
            </div>
        `;
    }
}

/**
 * Handle keydown in message input
 */
function handleMessageKeydown(event) {
    if (event.key === 'Enter' && !event.shiftKey) {
        event.preventDefault();
        sendMessage(event);
    }
}

// =========================== TYPING INDICATOR ===========================

/**
 * Handle typing in message input
 */
function handleTyping() {
    if (!state.connected) return;

    if (!state.isTyping) {
        state.isTyping = true;
        sendTypingStatus(true);
    }

    // Reset timer
    clearTimeout(state.typingTimer);
    state.typingTimer = setTimeout(stopTyping, CONFIG.typingTimeout);
}

/**
 * Stop typing indicator
 */
function stopTyping() {
    if (state.isTyping) {
        state.isTyping = false;
        sendTypingStatus(false);
    }
}

/**
 * Send typing status to server
 */
function sendTypingStatus(isTyping) {
    if (!state.connected) return;

    const typingStatus = {
        username: state.currentUser,
        typing: isTyping,
        roomId: state.currentRoomId
    };

    state.stompClient.send('/app/chat.typing', {}, JSON.stringify(typingStatus));
}

/**
 * Handle received typing status
 */
function onTypingReceived(payload) {
    const status = JSON.parse(payload.body);

    // Ignore own typing status
    if (status.username === state.currentUser) return;

    if (status.typing) {
        state.typingUsers.add(status.username);
    } else {
        state.typingUsers.delete(status.username);
    }

    updateTypingIndicator();
}

/**
 * Update typing indicator display
 */
function updateTypingIndicator() {
    const users = Array.from(state.typingUsers);

    if (users.length === 0) {
        elements.typingIndicator.innerHTML = '';
    } else if (users.length === 1) {
        elements.typingIndicator.innerHTML = `
            <span class="text-primary-400">${escapeHtml(users[0])}</span> is typing
            <span class="typing-dots ml-1"><span></span><span></span><span></span></span>
        `;
    } else if (users.length <= 3) {
        const names = users.slice(0, -1).join(', ') + ' and ' + users.slice(-1);
        elements.typingIndicator.innerHTML = `
            <span class="text-primary-400">${escapeHtml(names)}</span> are typing
            <span class="typing-dots ml-1"><span></span><span></span><span></span></span>
        `;
    } else {
        elements.typingIndicator.innerHTML = `
            <span class="text-primary-400">Several people</span> are typing
            <span class="typing-dots ml-1"><span></span><span></span><span></span></span>
        `;
    }
}

// =========================== ONLINE USERS ===========================

/**
 * Handle updated users list
 */
function onUsersUpdated(payload) {
    const users = JSON.parse(payload.body);

    // Update count
    elements.onlineCount.textContent = users.length;

    // Clear and rebuild user list
    elements.userList.innerHTML = '';

    users.forEach(username => {
        const userElement = document.createElement('div');
        userElement.className = 'user-item flex items-center gap-3 p-2 rounded-lg cursor-pointer';
        userElement.onclick = () => startPrivateMessage(username);

        // Generate color from username
        const hue = Math.abs(username.hashCode ? username.hashCode() : hashCode(username)) % 360;
        const color = `hsl(${hue}, 70%, 50%)`;

        const isCurrentUser = username === state.currentUser;

        userElement.innerHTML = `
            <div class="relative">
                <div class="user-avatar w-10 h-10 rounded-xl text-white" style="background: ${color}">
                    ${username.charAt(0).toUpperCase()}
                </div>
                <span class="online-indicator"></span>
            </div>
            <div class="flex-1 min-w-0">
                <p class="font-medium text-white truncate">${escapeHtml(username)}${isCurrentUser ? ' (you)' : ''}</p>
                <p class="text-xs text-green-400">Online</p>
            </div>
        `;

        elements.userList.appendChild(userElement);
    });
}

/**
 * Start a private message to a user
 */
function startPrivateMessage(username) {
    if (username === state.currentUser) return;

    elements.messageInput.value = `@${username} `;
    elements.messageInput.focus();

    // Close sidebar on mobile
    if (window.innerWidth < 1024) {
        toggleSidebar();
    }
}

// =========================== UI HELPERS ===========================

/**
 * Show chat page
 */
function showChatPage() {
    elements.loginPage.classList.add('hidden');
    elements.lobbyPage.classList.add('hidden');
    elements.chatPage.classList.remove('hidden');

    // Update room info
    const roomDisplayName = state.currentRoomName || 'Chat Room';
    if (elements.chatRoomTitle) {
        elements.chatRoomTitle.textContent = roomDisplayName;
    }
    if (elements.sidebarRoomName) {
        elements.sidebarRoomName.textContent = roomDisplayName;
    }

    // Update user info
    elements.currentUsername.textContent = state.currentUser;
    elements.currentUserAvatar.textContent = state.currentUser.charAt(0).toUpperCase();
    elements.currentUserAvatar.style.background = state.userColor || '#0ea5e9';

    // Clear old messages and show welcome
    clearMessages();

    // Focus message input
    setTimeout(() => elements.messageInput.focus(), 100);
}

/**
 * Show login page
 */
function showLoginPage() {
    elements.chatPage.classList.add('hidden');
    elements.loginPage.classList.remove('hidden');
}

/**
 * Toggle sidebar on mobile
 */
function toggleSidebar() {
    elements.sidebar.classList.toggle('-translate-x-full');
    elements.sidebar.classList.toggle('sidebar-open');
    elements.sidebarOverlay.classList.toggle('hidden');
}

/**
 * Logout user
 */
function logout() {
    disconnect();
    state.currentUser = null;
    state.userColor = null;
    state.typingUsers.clear();

    // Clear messages
    elements.messagesContainer.innerHTML = `
        <div class="text-center py-8">
            <div class="inline-flex items-center justify-center w-16 h-16 bg-gradient-to-br from-primary-500/20 to-primary-700/20 border border-primary-500/30 rounded-2xl mb-4">
                <svg class="w-8 h-8 text-primary-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 8h10M7 12h4m1 8l-4-4H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-3l-4 4z"></path>
                </svg>
            </div>
            <h3 class="text-lg font-medium text-white mb-1">Welcome to Plexus!</h3>
            <p class="text-gray-400 text-sm max-w-md mx-auto">
                Start chatting with others. Use <code class="px-1.5 py-0.5 bg-dark-100 rounded text-primary-400">@username</code> to send private messages.
            </p>
        </div>
    `;

    // Show landing page
    showLandingPage();

    // Clear form
    elements.username.value = '';
    elements.password.value = '';
}

/**
 * Scroll to bottom of messages
 */
function scrollToBottom() {
    elements.messagesContainer.scrollTo({
        top: elements.messagesContainer.scrollHeight,
        behavior: 'smooth'
    });
}

/**
 * Play notification sound
 */
function playNotificationSound() {
    try {
        elements.notificationSound.currentTime = 0;
        elements.notificationSound.play().catch(() => { });
    } catch (e) {
        // Ignore audio errors
    }
}

/**
 * Show toast notification
 */
function showToast(message, type = 'info') {
    const toast = document.createElement('div');
    toast.className = `toast ${type === 'success' ? 'toast-success' : type === 'error' ? 'toast-error' : ''}`;
    toast.textContent = message;
    document.body.appendChild(toast);

    setTimeout(() => {
        toast.style.opacity = '0';
        setTimeout(() => toast.remove(), 300);
    }, 3000);
}

// =========================== UTILITY FUNCTIONS ===========================

/**
 * Escape HTML to prevent XSS
 */
function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/**
 * Format timestamp
 */
function formatTime(timestamp) {
    if (!timestamp) return '';

    try {
        const date = new Date(timestamp);
        return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    } catch (e) {
        return '';
    }
}

/**
 * Hash code for strings (consistent color generation)
 */
function hashCode(str) {
    let hash = 0;
    for (let i = 0; i < str.length; i++) {
        const char = str.charCodeAt(i);
        hash = ((hash << 5) - hash) + char;
        hash = hash & hash;
    }
    return hash;
}

// Add hashCode method to String prototype if not exists
if (!String.prototype.hashCode) {
    String.prototype.hashCode = function () {
        return hashCode(this);
    };
}

// =========================== ROOM MANAGEMENT ===========================

/**
 * Show lobby page
 */
function showLobbyPage() {
    elements.loginPage.classList.add('hidden');
    elements.chatPage.classList.add('hidden');
    elements.lobbyPage.classList.remove('hidden');

    // Update lobby username
    if (elements.lobbyUsername) {
        elements.lobbyUsername.textContent = state.currentUser;
    }

    // Refresh room list
    refreshRoomList();
}

/**
 * Refresh the room list from server
 */
async function refreshRoomList() {
    try {
        const response = await fetch(`${CONFIG.serverUrl}/api/rooms`);
        const rooms = await response.json();

        if (rooms.length === 0) {
            elements.roomList.innerHTML = `
                <div class="text-center py-8 text-gray-500">
                    <svg class="w-12 h-12 mx-auto mb-3 opacity-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4"></path>
                    </svg>
                    <p>No rooms available yet.</p>
                    <p class="text-sm">Create one to get started!</p>
                </div>
            `;
        } else {
            elements.roomList.innerHTML = rooms.map(room => `
                <div class="flex items-center justify-between p-3 bg-dark-200/50 rounded-lg hover:bg-dark-200 transition-all">
                    <div class="flex items-center space-x-3">
                        <div class="w-10 h-10 bg-gradient-to-br from-primary-500 to-primary-700 rounded-lg flex items-center justify-center">
                            <svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 8h2a2 2 0 012 2v6a2 2 0 01-2 2h-2v4l-4-4H9a1.994 1.994 0 01-1.414-.586m0 0L11 14h4a2 2 0 002-2V6a2 2 0 00-2-2H5a2 2 0 00-2 2v6"></path>
                            </svg>
                        </div>
                        <div>
                            <p class="font-medium text-white">${escapeHtml(room.displayName)}</p>
                            <p class="text-xs text-gray-400">${room.memberCount} member${room.memberCount !== 1 ? 's' : ''} • Created by ${escapeHtml(room.creatorUsername)}</p>
                        </div>
                    </div>
                    <button onclick="joinRoom('${room.id}', '${escapeHtml(room.displayName)}')" 
                        class="px-4 py-2 bg-primary-600 hover:bg-primary-500 text-white text-sm font-medium rounded-lg transition-all">
                        Join
                    </button>
                </div>
            `).join('');
        }
    } catch (error) {
        console.error('Error fetching rooms:', error);
        elements.roomList.innerHTML = `
            <div class="text-center py-4 text-red-400">
                <p>Failed to load rooms. Is the server running?</p>
            </div>
        `;
    }
}

/**
 * Create a new room
 */
async function createRoom(event) {
    event.preventDefault();

    const roomName = elements.roomName.value;

    try {
        const response = await fetch(`${CONFIG.serverUrl}/api/rooms`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                name: roomName,
                username: state.currentUser
            })
        });

        const data = await response.json();

        if (data.room) {
            const room = data.room;

            // If secret room, show the ID for sharing
            if (room.isSecret || room.secret) {
                elements.secretRoomInfo.classList.remove('hidden');
                elements.secretRoomId.value = room.id;
                showToast('Secret room created! Share the ID to invite others.', 'success');
            } else {
                // Join the room directly
                joinRoom(room.id, room.displayName);
            }

            // Clear form
            elements.roomName.value = '';

            // Refresh room list
            refreshRoomList();
        }
    } catch (error) {
        console.error('Error creating room:', error);
        showToast('Failed to create room', 'error');
    }
}

/**
 * Join a room by clicking on it
 */
function joinRoom(roomId, roomName) {
    state.currentRoomId = roomId;
    state.currentRoomName = roomName;

    // Hide secret room info if visible
    elements.secretRoomInfo.classList.add('hidden');

    // Connect to WebSocket and join the room
    connectWebSocket();
}

/**
 * Join a room by ID (from the form)
 */
async function joinRoomById(event) {
    event.preventDefault();

    const roomId = elements.joinRoomId.value.trim();

    if (!roomId) {
        showJoinRoomError('Please enter a room ID');
        return;
    }

    try {
        // Check if room exists
        const response = await fetch(`${CONFIG.serverUrl}/api/rooms/${roomId}`);

        if (response.ok) {
            const room = await response.json();
            joinRoom(room.id, room.displayName);
        } else {
            showJoinRoomError('Room not found. Check the ID and try again.');
        }
    } catch (error) {
        console.error('Error joining room:', error);
        showJoinRoomError('Failed to join room. Is the server running?');
    }
}

/**
 * Show join room error
 */
function showJoinRoomError(message) {
    elements.joinRoomError.textContent = message;
    elements.joinRoomError.classList.remove('hidden');
    setTimeout(() => {
        elements.joinRoomError.classList.add('hidden');
    }, 3000);
}

/**
 * Copy secret room ID to clipboard
 */
function copySecretRoomId() {
    elements.secretRoomId.select();
    document.execCommand('copy');
    showToast('Room ID copied to clipboard!', 'success');
}

/**
 * Leave current room and go back to lobby
 */
function leaveCurrentRoom() {
    if (state.stompClient && state.connected && state.currentRoomId) {
        // Send leave message
        const leaveMessage = {
            sender: state.currentUser,
            roomId: state.currentRoomId,
            type: 'LEAVE'
        };
        state.stompClient.send('/app/chat.room.leave', {}, JSON.stringify(leaveMessage));
    }

    // Disconnect
    disconnect();

    // Reset room state
    state.currentRoomId = null;
    state.currentRoomName = null;

    // Clear messages
    clearMessages();

    // Show lobby
    showLobbyPage();
}

/**
 * Logout from lobby (go back to login)
 */
function logoutFromLobby() {
    state.currentUser = null;
    state.userColor = null;

    elements.lobbyPage.classList.add('hidden');
    showLandingPage();

    // Clear form
    elements.username.value = '';
    elements.password.value = '';
}

/**
 * Clear chat messages
 */
function clearMessages() {
    elements.messagesContainer.innerHTML = `
        <div class="text-center py-8">
            <div class="inline-flex items-center justify-center w-16 h-16 bg-gradient-to-br from-primary-500/20 to-primary-700/20 border border-primary-500/30 rounded-2xl mb-4">
                <svg class="w-8 h-8 text-primary-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 8h10M7 12h4m1 8l-4-4H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-3l-4 4z"></path>
                </svg>
            </div>
            <h3 class="text-lg font-medium text-white mb-1">Welcome to ${escapeHtml(state.currentRoomName || 'Plexus')}!</h3>
            <p class="text-gray-400 text-sm max-w-md mx-auto">
                Start chatting with others. Use <code class="px-1.5 py-0.5 bg-dark-100 rounded text-primary-400">@username</code> to send private messages.
            </p>
        </div>
    `;
}


/**
 * Show Landing Page
 */
function showLandingPage() {
    elements.landingPage.classList.remove('hidden');
    elements.loginPage.classList.add('hidden');
    elements.lobbyPage.classList.add('hidden');
    elements.chatPage.classList.add('hidden');
}

/**
 * Show Login/Register Page
 */
function showLoginPage(isLogin = true) {
    elements.landingPage.classList.add('hidden');
    elements.loginPage.classList.remove('hidden');
    elements.lobbyPage.classList.add('hidden');
    elements.chatPage.classList.add('hidden');

    if (isLogin) {
        switchToLogin();
    } else {
        switchToRegister();
    }
}

/**
 * Show Lobby Page
 */
function showLobbyPage() {
    elements.landingPage.classList.add('hidden');
    elements.loginPage.classList.add('hidden');
    elements.lobbyPage.classList.remove('hidden');
    elements.chatPage.classList.add('hidden');

    if (state.currentUser) {
        elements.lobbyUsername.textContent = state.currentUser;
        refreshRoomList();
    }
}

/**
 * Show Chat Page
 */
function showChatPage() {
    elements.landingPage.classList.add('hidden');
    elements.loginPage.classList.add('hidden');
    elements.lobbyPage.classList.add('hidden');
    elements.chatPage.classList.remove('hidden');

    elements.currentUsername.textContent = state.currentUser;
    elements.sidebarRoomName.textContent = state.currentRoomName;
    elements.chatRoomTitle.textContent = state.currentRoomName || 'Plexus';

    // Set avatar
    elements.currentUserAvatar.textContent = state.currentUser.charAt(0).toUpperCase();
    elements.currentUserAvatar.style.backgroundColor = state.userColor || '#3b82f6';
}
