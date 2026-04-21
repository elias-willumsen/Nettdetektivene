import axios from "axios";

const api = axios.create({
    baseURL: '/api',
    headers: { 'Content-Type': 'application/json'},
})

api.interceptors.response.use( (response) => response, (error) => {
  if(error.response) {
    const status = error.response.status;
    const apiMessage = error.response.data?.message;

    let message = apiMessage || "An error occured";

    switch (status) {
      case 400:
        message = apiMessage || "Bad request";
        break;
      case 401:
        message = apiMessage || "Unknowned user, please log in"
        break;
      case 403:
        message = apiMessage || "Not permited to access"
        break;
      case 404:
        message = apiMessage || "Resoure not found";
        break;
      case 409:
        message = apiMessage || "Conflict";
        break;
      case 500:
        message = apiMessage || "Server error, please try again"
        break;
    }
    return Promise.reject({message, status});
  }

  if(error.request) {
    return Promise.reject({
      message: "Network error, coud not reach server",
      status: null
    });
  }

  return Promise.reject({
    message: "Unknow error ¯\_(ツ)_/¯",
    status: null
  })

});

export default api
