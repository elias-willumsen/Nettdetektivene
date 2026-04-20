import axios from "axios";

const api = axios.create({
    baseURL: '/api',
    headers: { 'Content-Type': 'application/json'},
})

api.interceptors.response.use( (response) => response, (error) => {
  if(error.response) {
    const status = error.response.status;

    let message = "Error encountered";

    switch (status) {
      case 400:
        message = "Bad request";
        break;
      case 401:
        message = "Unknowned user, please log in"
        break;
      case 403:
        message = "Not permited to access"
        break;
      case 404:
        message = "Resoure not found";
        break;
      case 500:
        message = "Server error, please try again"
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
