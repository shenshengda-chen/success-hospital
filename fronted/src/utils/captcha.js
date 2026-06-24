/**
 * 图形验证码生成工具
 * 基于Canvas实现的纯前端验证码
 */

class Captcha {
    constructor(options = {}) {
        this.options = {
            length: 4, // 验证码长度
            width: 120, // 画布宽度
            height: 40, // 画布高度
            fontSize: 24, // 字体大小
            charPool: 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789', // 字符池
            lineCount: 4, // 干扰线数量
            dotCount: 20, // 干扰点数量
            ...options
        };
    }

    /**
     * 生成随机验证码
     */
    generateCode() {
        let code = '';
        for (let i = 0; i < this.options.length; i++) {
            const randomIndex = Math.floor(Math.random() * this.options.charPool.length);
            code += this.options.charPool[randomIndex];
        }
        return code;
    }

    /**
     * 生成验证码图片
     */
    generate() {
        const canvas = document.createElement('canvas');
        const ctx = canvas.getContext('2d');
        
        canvas.width = this.options.width;
        canvas.height = this.options.height;

        // 绘制背景
        ctx.fillStyle = this.getRandomColor(240, 255);
        ctx.fillRect(0, 0, this.options.width, this.options.height);

        // 生成验证码
        const code = this.generateCode();

        // 绘制验证码字符
        for (let i = 0; i < code.length; i++) {
            const char = code[i];
            ctx.font = `${this.options.fontSize}px Arial`;
            ctx.fillStyle = this.getRandomColor(50, 160);
            ctx.textAlign = 'center';
            ctx.textBaseline = 'middle';
            
            // 字符旋转角度
            const angle = (Math.random() - 0.5) * 0.5;
            
            // 字符位置
            const x = 20 + i * (this.options.width - 40) / code.length;
            const y = this.options.height / 2;
            
            // 保存当前状态
            ctx.save();
            
            // 移动到字符位置并旋转
            ctx.translate(x, y);
            ctx.rotate(angle);
            
            // 绘制字符
            ctx.fillText(char, 0, 0);
            
            // 恢复状态
            ctx.restore();
        }

        // 绘制干扰线
        for (let i = 0; i < this.options.lineCount; i++) {
            ctx.strokeStyle = this.getRandomColor(150, 200);
            ctx.lineWidth = Math.random() * 2 + 1;
            ctx.beginPath();
            ctx.moveTo(
                Math.random() * this.options.width,
                Math.random() * this.options.height
            );
            ctx.lineTo(
                Math.random() * this.options.width,
                Math.random() * this.options.height
            );
            ctx.stroke();
        }

        // 绘制干扰点
        for (let i = 0; i < this.options.dotCount; i++) {
            ctx.fillStyle = this.getRandomColor(150, 200);
            ctx.beginPath();
            ctx.arc(
                Math.random() * this.options.width,
                Math.random() * this.options.height,
                Math.random() * 2 + 1,
                0,
                Math.PI * 2
            );
            ctx.fill();
        }

        return {
            code: code.toLowerCase(), // 转换为小写用于验证
            image: canvas.toDataURL('image/png')
        };
    }

    /**
     * 生成随机颜色
     */
    getRandomColor(min, max) {
        const r = Math.floor(Math.random() * (max - min) + min);
        const g = Math.floor(Math.random() * (max - min) + min);
        const b = Math.floor(Math.random() * (max - min) + min);
        return `rgb(${r}, ${g}, ${b})`;
    }
}

// 创建默认实例
const captcha = new Captcha();

export default captcha;