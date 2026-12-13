
import axios from 'axios';

const api = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
    timeout: 20000
});

// Public endpoints must not receive old JWT tokens.
api.interceptors.request.use(config => {
    const publicEndpoints = [
        '/auth/login',
        '/auth/register'
    ];

    const isPublic = publicEndpoints.includes(config.url);

    if (isPublic) {
        delete config.headers.Authorization;
        return config;
    }

    const token = localStorage.getItem('uniflow-token');

    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
});

// Handle expired authentication.
api.interceptors.response.use(
    response => response,

    error => {
        if (
            error.response?.status === 401 &&
            !['/auth/login','/auth/register','/auth/change-password'].includes(error.config?.url)
        ) {
            localStorage.removeItem('uniflow-token');
            localStorage.removeItem('uniflow-user');

            window.dispatchEvent(
                new Event('uniflow-expired')
            );
        }

        return Promise.reject(error);
    }
);

export const get = async (path, params) =>
    (await api.get(path, { params })).data;

export const send = async (method, path, data, params) =>
    (await api.request({
        method,
        url: path,
        data,
        params
    })).data;

export const message = error => [
    error.response?.data?.message ||
    (
        error.response
            ? `Request failed (${error.response.status})`
            : 'Cannot reach the API Gateway. Check backend services.'
    ),
    ...Object.values(
        error.response?.data?.fieldErrors || {}
    )
].join(' · ');

export default api;
