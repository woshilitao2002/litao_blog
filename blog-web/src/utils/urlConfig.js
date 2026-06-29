const urlConfig={
  getUrl:(url)=>{
    console.log("urlConfig.getUrl",url);

    return import.meta.env.VITE_MINIO_URL+url;
  }
}


export default urlConfig;