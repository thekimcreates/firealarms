// Procedural artwork for the device. Run with Node and sharp (npm install --no-save sharp).
const sharp = require("sharp");
const root = __dirname + "/../src/main/resources/assets/systemsensor/";
const rect = (x,y,w,h,r,c) => `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="${r}" fill="${c}"/>`;
const circle = (x,y,r,c) => `<circle cx="${x}" cy="${y}" r="${r}" fill="${c}"/>`;
const gradient = (name, kind, colors) => `<${kind}Gradient id="${name}" x2="0" y2="1">` +
    colors.map(([t,c,a=1]) => `<stop offset="${t}" stop-color="${c}" stop-opacity="${a}"/>`).join("") +
    `</${kind}Gradient>`;
const defs = "<defs>" +
    gradient("red","linear",[[0,"#f24c46"],[.15,"#db1f28"],[.67,"#cc1322"],[1,"#ac101b"]]) +
    gradient("glass","radial",[[0,"#fefbdb"],[.41,"#f3e4d0"],[.47,"#756066"],[.53,"#fff"],[.61,"#942f28"],
        [.66,"#f9ffff"],[.78,"#d9e2e5"],[.83,"#5d4a47"],[.89,"#c8bfc1"],[.97,"#645253"],[1,"#3c2120"]]) +
    gradient("prism","linear",[[0,"#b9adaf"],[.07,"#fff"],[.24,"#abb7c0"],[.33,"#f9feff"],[.68,"#fdfbf4"],[.9,"#9e9ca1"],[1,"#fff"]]) +
    gradient("flare","radial",[[0,"#ffffff"],[.16,"#fffcf5"],[.25,"#fff6db"],[.36,"#8e837c"],[.52,"#493935"],[.75,"#160e09"],[1,"#000000"]]) +
    "</defs>";

// In the front projection one SVG unit is one millimetre. Origin at (60,72).
let front = rect(0,0,121,145,0,"url(#red)");
front += rect(20,12,80,119,19,"#99101b") + rect(21,13,78,117,18,"#c31622");
front += rect(27,19,66,106,12,"#ec4142") + rect(27.5,19.5,65,105,11.5,"url(#red)");
function slot(x,y,h,open) {
    const top=y-h/2;
    return rect(x-1.4,top+0.45,2.8,h,1.35,"#ec5551") +
        rect(x-1.4,top-0.25,2.8,h,1.35,open?"#4f0b14":"#9a111a") +
        rect(x-1.12,top+0.22,2.24,h-0.45,1.1,open?"#1c0b12":"#e04a43");
}
for(let col=-6;col<=6;col++) {
    const odd = Math.abs(col)%2;
    const x=60+4.03*col;
    for(let row=0;row<12;row++) {
        let y=26.7+(1-odd)*3.96+row*7.96;
        if(y>118 || Math.hypot(x-60,y-87.5)<26.4) continue;
        const open = Math.abs(col+1)+Math.abs((y-42.65)/3.98)<4.3;
        front += slot(x,y,5.25,open);
    }
    if(!odd && Math.abs(col)<6) front+=slot(x,25.2,2.6,false);
}
for (let x of [26.6,93.4]) for(let i=0;i<12;i++) front+=slot(x,34+i*8.05,5.1,false);
for(let [x,y] of [[28.4,21.3],[56,15.3],[64,15.3],[91.6,21.3],[83.5,111.7]]) {
    front+=circle(x,y,2.45,"#ed534d")+circle(x,y-.2,2.24,"#96131b")+circle(x,y,1.7,x<60?"#45090f":"#d64342");
}
// Candela indicator, the screw recess, and the crosshead fastener.
front += rect(41,110.7,8.2,8.6,.7,"#881019")+rect(41.5,111,7.2,4.8,.6,"#e4e0d3")+
    '<path d="M43 112.6l.9-.6v2.9m1 0h-1.8m4.1-2.9h-1.7v1.35h1.7v1.5h-1.7" fill="none" stroke="#211e1d" stroke-width=".56"/>'+
    '<path d="M52 141L55 127H65L68 141Z" fill="#8b1017"/>'+
    circle(60,133,4.65,"#590a15")+circle(60,133,3.65,"#a2413d")+
    '<path d="M60 130V136M57 133H63" stroke="#463236" stroke-width="1.65"/>';
let lens = circle(0,0,21,"url(#glass)");
for(let i=0;i<4;i++) {
    lens+=`<g transform="rotate(${i*90})"><rect x="-6.25" y="-19" width="12.5" height="18" rx="5.8" fill="url(#prism)" fill-opacity=".84" stroke="#ffffff" stroke-width=".4"/>
    <path d="M-5 -14Q0 -16 5 -14 M-5 -12 Q0 -14 5 -12" stroke="#e6f5f7" stroke-width=".8" fill="none"/></g>`;
}
lens+=rect(-7.2,-7,14.4,14,3.7,"#a89a72")+rect(-6.8,-6.65,13.6,13.3,3.3,"#fff079")+
    '<path d="M-5 -5H5L3 -3V3L5 5H-5L-3 3V-3Z" fill="#d9ccb1"/>'+
    rect(-3.1,-3.1,6.2,6.2,.4,"#827971")+rect(-2.3,-2.3,4.6,4.6,.4,"#ffe857")+
    '<path d="M-15 -6 Q-12 -15 -4 -15 M7 13 Q11 11 13 7" stroke="white" stroke-opacity=".75" stroke-width="1.15" fill="none"/>';
const letters = `<g transform="translate(129 57)" fill="#fff6ec">
    <path d="M0 0H12V3H4V5.4H10V8.5H4V13H0Z M4 16H8V29H4Z"/>
    <path fill-rule="evenodd" d="M0 32H8Q12 32 12 36.5Q12 39 9 40L13 45H8.2L5 40H4V45H0Z M4 35V37.7H7Q8 37.7 8 36.3Q8 35 7 35Z"/>
    <path d="M0 48H12V51H4V53H11V56H4V58H12V61H0Z"/></g>`;
const render = (art,view,size,path) => sharp(Buffer.from(
    `<svg xmlns="http://www.w3.org/2000/svg" width="${size}" height="${size}" viewBox="${view}">${defs}${art}</svg>`
)).png().toFile(root+path);
const atlas = front + `<g transform="translate(152 24)">${lens}</g>` +
    rect(126,54,19,68,0,"#d61924")+letters+rect(127,127,130,130,0,"black")+circle(192,192,63,"url(#flare)")+rect(246,0,10,10,0,"white");
const icon = rect(0,0,158,158,24,"#301117") + '<g transform="translate(19 7)">' +
    rect(0,0,120,144,21,"#f12d32") + '<g transform="translate(8 6) scale(.864 .91)">' +
    rect(0,0,120,144,20,"#bf121c")+'<clipPath id="face"><rect x="20" y="10" width="80" height="124" rx="14"/></clipPath>'+
    '<g clip-path="url(#face)">'+front+'</g>'+circle(60,87.5,25,"#ab131c")+
    `<g transform="translate(60 87.5)">${lens}</g>`+
    `<g transform="translate(-126 -16)">${letters}</g><g transform="translate(-25 -16)">${letters}</g></g></g>`;
Promise.all([
    render(atlas,"0 0 256 256",1024,"textures/entity/p2rled.png"),
    render(icon,"0 0 158 158",128,"icon.png"),
    render(rect(0,0,16,16,0,"url(#red)"),"0 0 16 16",16,"textures/block/red_housing.png")
]).catch(e => {console.error(e); process.exitCode=1;});
