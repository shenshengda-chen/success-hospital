import axios from "axios";
import { getToken } from "@/utils/storage.js";
import { handleJwtRejected, isJwtRejected } from "@/api/response.js";

const request = axios.create({
    baseURL: process.env.VUE_APP_API_BASE || "",
    timeout: 8000,
});

request.interceptors.request.use(
    (config) => {
        const token = getToken();
        if (token !== null && token !== "null" && token !== "") {
            config.headers["token"] = token;
        }
        return config;
    },
    (error) => Promise.reject(error)
);

request.interceptors.response.use(
    (response) => {
        if (isJwtRejected(response.data)) {
            handleJwtRejected(response.data);
            return Promise.reject(new Error(response.data.msg));
        }
        return response;
    },
    (error) => Promise.reject(error)
);

export default request;
