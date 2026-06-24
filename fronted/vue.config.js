
module.exports = {
    lintOnSave: false,
    devServer: {
        host: "localhost",
        port: 8090,
        https: false,
        proxy: {
            "/api": {
                target: "http://localhost:8091",
                changeOrigin: true,
                pathRewrite: { "^/api": "" },
            },
        },
        overlay: {
            warning: false,
            errors: false,
        },
    },
};
