let ar=[
  {
    year:"2024",
    list:[
      {
        id:1,
        name:'litao1'
      },
       {
        id:2,
        name:'gaojie1'
      }
    ]
  },
    {
    year:"2025",
    list:[
      {
        id:3,
        name:'litao2'
      },
       {
        id:4,
        name:'gaojie2'
      }
    ],

  },
     {
    year:"2024",
    list:[
      {
        id:5,
        name:'litao2'
      },
       {
        id:6,
        name:'gaojie2'
      }
    ]
  },
  {
       year:"2025",
    list:[
      {
        id:7,
        name:'litao3'
      },
       {
        id:8,
        name:'gaojie3'
      }
    ]
  }
]

const arEx=()=>{
 ar.map(item=>{
  let list=[]
    let obj={

    }
    if(obj?.year===item.year)
    {
console.log("存在")
    }
    else{
obj
    }
    return item.year
  })

}
arEx()